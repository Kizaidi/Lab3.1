package billing;

import exceptions.DuplicateSubscriptionException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidSubscriptionException;
import exceptions.SubscriptionNotFoundException;
import model.Subscription;
import service.Notification;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Биллинг сервиса StreamBox: имитирует простейшую базу данных клиентов.
 * <p>
 * Хранилищем служит {@link HashMap}: ключ — адрес электронной почты клиента,
 * значение — объект его подписки. Хеш-таблица выбрана потому, что поиск записи
 * по ключу выполняется в среднем за время O(1) независимо от числа клиентов,
 * тогда как последовательный перебор списка {@code ArrayList} потребовал бы
 * O(N) сравнений.
 */
public class Billing {

    /** Общее число оплат по всей системе (статическое поле). */
    private static int totalPaymentsCount = 0;

    /** Суммарная выручка сервиса по всей системе (статическое поле). */
    private static double totalRevenue = 0.0;

    /** База данных подписок: ключ — e-mail клиента. */
    private final Map<String, Subscription> database = new HashMap<>();

    /** Сервис оповещения, внедряемый через конструктор. */
    private final Notification notificationService;

    /**
     * Конструктор с внедрением зависимости.
     *
     * @param notificationService реализация сервиса оповещения
     */
    public Billing(Notification notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("Сервис оповещения не может быть null");
        }
        this.notificationService = notificationService;
    }

    /**
     * Регистрирует клиента в базе данных.
     * <p>
     * Перед вызовом {@code put()} выполняется проверка {@code containsKey()},
     * иначе новая запись молча затёрла бы уже существующую подписку.
     *
     * @param email        адрес электронной почты (ключ)
     * @param subscription регистрируемая подписка
     * @throws DuplicateSubscriptionException если клиент с таким e-mail уже есть
     * @throws InvalidSubscriptionException   если подписка не проходит валидацию
     */
    public void registerSubscription(String email, Subscription subscription)
            throws DuplicateSubscriptionException {
        if (subscription == null) {
            throw new InvalidSubscriptionException("Подписка не может быть null");
        }
        subscription.validate();
        String key = email == null ? subscription.getEmail() : email.trim().toLowerCase();
        if (database.containsKey(key)) {
            throw new DuplicateSubscriptionException(
                    "Клиент с e-mail " + key + " уже зарегистрирован в StreamBox");
        }
        database.put(key, subscription);
    }

    /**
     * Проводит оплату подписки по адресу электронной почты.
     *
     * @param email адрес электронной почты клиента
     * @return списанная сумма
     * @throws SubscriptionNotFoundException если подписки с таким e-mail нет в базе
     * @throws InsufficientFundsException    если на счёте клиента недостаточно средств
     */
    public double processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, InsufficientFundsException {
        Subscription subscription = database.get(email == null ? "" : email.trim().toLowerCase());
        if (subscription == null) {
            throw new SubscriptionNotFoundException(
                    "Пользователь с email " + email + " не зарегистрирован в StreamBox!");
        }

        double amount = subscription.calculateBillingPrice();
        subscription.withdraw(amount);

        totalPaymentsCount++;
        totalRevenue += amount;

        notificationService.notifyClient(subscription,
                "оплачена подписка %s на сумму %.2f руб.".formatted(subscription.getPlanName(), amount));
        return amount;
    }

    /**
     * Ищет подписку по e-mail.
     *
     * @param email адрес электронной почты
     * @return найденная подписка
     * @throws SubscriptionNotFoundException если записи нет в базе
     */
    public Subscription findByEmail(String email) throws SubscriptionNotFoundException {
        Subscription subscription = database.get(email == null ? "" : email.trim().toLowerCase());
        if (subscription == null) {
            throw new SubscriptionNotFoundException(
                    "Подписка с e-mail " + email + " не найдена в базе StreamBox");
        }
        return subscription;
    }

    /**
     * Суммарная стоимость всех подписок в базе (обход коллекции циклом for-each).
     *
     * @return общая выручка за месяц
     */
    public double calculateTotalRevenue() {
        double sum = 0.0;
        for (Subscription subscription : database.values()) {
            sum += subscription.calculateBillingPrice();
        }
        return sum;
    }

    /**
     * Количество подписок указанного тарифа.
     *
     * @param planName название тарифа
     * @return число подписок
     */
    public int countByPlan(String planName) {
        int count = 0;
        for (Subscription subscription : database.values()) {
            if (subscription.getPlanName().equalsIgnoreCase(planName)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Количество подписок в разрезе тарифов.
     *
     * @return карта «тариф — число подписок»
     */
    public Map<String, Integer> countGroupedByPlan() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Subscription subscription : database.values()) {
            String plan = subscription.getPlanName();
            result.put(plan, result.getOrDefault(plan, 0) + 1);
        }
        return result;
    }

    /** @return число записей в базе */
    public int size() {
        return database.size();
    }

    /** @return неизменяемое представление базы данных */
    public Map<String, Subscription> getDatabase() {
        return Map.copyOf(database);
    }

    public static int getTotalPaymentsCount() {
        return totalPaymentsCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    /** Обнуляет статическую статистику. */
    public static void resetStats() {
        totalPaymentsCount = 0;
        totalRevenue = 0.0;
    }

    /** Выводит в консоль отформатированный отчёт о состоянии системы. */
    public static void printGlobalStats() {
        System.out.println("=".repeat(56));
        System.out.println("            ГЛОБАЛЬНАЯ СТАТИСТИКА STREAMBOX");
        System.out.println("=".repeat(56));
        System.out.printf("Проведено оплат    : %d%n", totalPaymentsCount);
        System.out.printf("Суммарная выручка  : %.2f руб.%n", totalRevenue);
        System.out.println("=".repeat(56));
    }
}

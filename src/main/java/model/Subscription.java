package model;

import exceptions.InsufficientFundsException;
import exceptions.InvalidEmailException;
import exceptions.InvalidSubscriptionException;
import exceptions.PromoCodeExpiredException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Абстрактный базовый класс подписки сервиса StreamBox.
 * <p>
 * По сравнению с лабораторной работой № 2 поле единичной опции заменено
 * динамическим списком: теперь к подписке можно подключить неограниченное
 * количество дополнительных услуг. Для объявления используется интерфейс
 * {@link List}, а для инициализации — реализация {@link ArrayList}, что
 * позволяет при необходимости заменить реализацию, не трогая остальной код.
 */
public abstract class Subscription {

    /** Тариф, подставляемый сокращённым конструктором по умолчанию. */
    public static final String DEFAULT_PLAN = "BASIC";

    /** Базовая проверка адреса электронной почты. */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Имя владельца подписки. */
    private final String ownerName;

    /** Адрес электронной почты — уникальный ключ клиента в базе данных. */
    private final String email;

    /** Название тарифа: BASIC, STANDARD, PREMIUM или FAMILY. */
    private final String planName;

    /** Базовая стоимость тарифа в месяц, руб. */
    private final double baseMonthlyPrice;

    /** Список подключённых дополнительных услуг (ЛР № 3: ArrayList вместо одной опции). */
    private final List<Option> options = new ArrayList<>();

    /** Применённый промокод (не более одного на подписку). */
    private PromoCode appliedPromo = null;

    /** Баланс лицевого счёта клиента, руб. */
    private double balance = 0.0;

    /**
     * Основной конструктор.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param planName         название тарифа
     * @param baseMonthlyPrice базовая стоимость тарифа в месяц
     * @throws InvalidSubscriptionException если имя пустое или стоимость не положительна
     * @throws InvalidEmailException        если адрес почты не проходит валидацию
     */
    protected Subscription(String ownerName, String email, String planName, double baseMonthlyPrice) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new InvalidSubscriptionException("Имя владельца подписки не может быть пустым");
        }
        validateEmail(email);
        if (planName == null || planName.isBlank()) {
            throw new InvalidSubscriptionException("Название тарифа не может быть пустым");
        }
        if (Double.isNaN(baseMonthlyPrice) || Double.isInfinite(baseMonthlyPrice)) {
            throw new InvalidSubscriptionException("Стоимость тарифа должна быть конечным числом");
        }
        if (baseMonthlyPrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Отрицательная или нулевая стоимость подписки для " + email + ": " + baseMonthlyPrice);
        }
        this.ownerName = ownerName;
        this.email = email.trim().toLowerCase();
        this.planName = planName.toUpperCase();
        this.baseMonthlyPrice = baseMonthlyPrice;
    }

    /**
     * Сокращённый конструктор: тариф {@link #DEFAULT_PLAN}.
     * Реализован цепочкой конструкторов через {@code this(...)}.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param baseMonthlyPrice базовая стоимость тарифа
     */
    protected Subscription(String ownerName, String email, double baseMonthlyPrice) {
        this(ownerName, email, DEFAULT_PLAN, baseMonthlyPrice);
    }

    /**
     * Проверяет адрес электронной почты регулярным выражением.
     *
     * @param email проверяемый адрес
     * @throws InvalidEmailException если адрес некорректен
     */
    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidEmailException("E-mail клиента не может быть пустым");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidEmailException("Некорректный адрес электронной почты: " + email);
        }
    }

    /**
     * Итоговая стоимость подписки за месяц. Реализуется наследниками
     * (полиморфизм: конкретный алгоритм выбирается во время выполнения).
     *
     * @return стоимость подписки с учётом списка опций, промокода и правил тарифа
     */
    public abstract double calculateBillingPrice();

    /**
     * Добавляет дополнительную услугу в список подписки.
     *
     * @param option подключаемая услуга
     * @throws IllegalArgumentException если передан {@code null}
     */
    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Нельзя подключить опцию null к подписке " + email);
        }
        options.add(option);
    }

    /**
     * Применяет промокод к подписке.
     *
     * @param promo применяемый промокод
     * @throws PromoCodeExpiredException если срок действия промокода истёк
     */
    public void applyPromoCode(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null");
        }
        if (promo.isExpired()) {
            throw new PromoCodeExpiredException("Срок действия промокода " + promo.getCode()
                    + " истёк " + promo.getExpirationDate());
        }
        this.appliedPromo = promo;
    }

    /**
     * Суммарная стоимость всех подключённых услуг.
     * Обход коллекции выполняется циклом for-each.
     *
     * @return сумма стоимостей опций
     */
    public double calculateOptionsPrice() {
        double sum = 0.0;
        for (Option option : options) {
            sum += option.getMonthlyPrice();
        }
        return sum;
    }

    /**
     * Проверяет инвариант подписки перед записью в базу данных.
     *
     * @throws InvalidSubscriptionException если подписка некорректна
     */
    public void validate() {
        if (baseMonthlyPrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Отрицательная стоимость подписки для " + email + ": " + baseMonthlyPrice);
        }
        if (ownerName.isBlank()) {
            throw new InvalidSubscriptionException("Пустое имя владельца подписки " + email);
        }
    }

    /**
     * Пополняет лицевой счёт клиента.
     *
     * @param amount сумма пополнения
     */
    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной: " + amount);
        }
        balance += amount;
    }

    /**
     * Списывает сумму с лицевого счёта клиента.
     *
     * @param amount списываемая сумма
     * @throws InsufficientFundsException если средств на счёте недостаточно
     */
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException(
                    "Недостаточно средств на счёте %s: нужно %.2f руб., доступно %.2f руб."
                            .formatted(email, amount, balance));
        }
        balance -= amount;
    }

    /**
     * Применяет промокод к сумме, если он есть.
     *
     * @param price сумма до скидки
     * @return сумма после скидки
     */
    protected double applyPromo(double price) {
        return appliedPromo == null ? price : appliedPromo.applyTo(price);
    }

    /**
     * Округление денежной суммы до двух знаков после запятой.
     *
     * @param value сумма
     * @return округлённая сумма
     */
    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPlanName() {
        return planName;
    }

    public double getBaseMonthlyPrice() {
        return baseMonthlyPrice;
    }

    /** @return неизменяемое представление списка опций (защита от правки извне) */
    public List<Option> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public PromoCode getAppliedPromo() {
        return appliedPromo;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return "%s [%s], тариф %s, база %.2f руб., опций: %d, промокод: %s".formatted(
                ownerName, email, planName, baseMonthlyPrice, options.size(),
                appliedPromo == null ? "нет" : appliedPromo.getCode());
    }
}

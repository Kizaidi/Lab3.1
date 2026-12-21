package app;

import billing.Billing;
import exceptions.DuplicateSubscriptionException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidEmailException;
import exceptions.InvalidPromoCodeException;
import exceptions.InvalidSubscriptionException;
import exceptions.PromoCodeExpiredException;
import exceptions.SubscriptionNotFoundException;
import model.FamilySubscription;
import model.Option;
import model.PromoCode;
import model.Subscription;
import model.UserSubscription;
import service.EmailNotification;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

/**
 * Точка входа приложения StreamBox (лабораторная работа № 3, часть 1).
 * <p>
 * Демонстрирует работу динамических коллекций ({@code ArrayList} опций,
 * {@code HashMap} клиентов) и контролируемое поведение программы при
 * возникновении сбоев: все исключения перехватываются в блоках try-catch,
 * и приложение доходит до конца без аварийного завершения.
 */
public class Main {

    public static void main(String[] args) {
        // Корректный вывод кириллицы при запуске из системного терминала.
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        Billing billing = new Billing(new EmailNotification());

        printHeader("1. НАПОЛНЕНИЕ БАЗЫ ДАННЫХ (HashMap + ArrayList опций)");
        try {
            UserSubscription premium = new UserSubscription(
                    "Иван Петров", "ivan.petrov@streambox.ru", "PREMIUM", 899.0, false);
            premium.addOption(new Option("Качество 4К", 299.0));
            premium.addOption(new Option("Отключение рекламы", 199.0));
            premium.addOption(new Option("Пакет спортивных каналов", 149.0));
            premium.applyPromoCode(new PromoCode("STREAM-15", 15, LocalDate.now().plusMonths(2)));
            premium.topUp(2000.0);
            billing.registerSubscription(premium.getEmail(), premium);

            UserSubscription standard = new UserSubscription(
                    "Мария Соколова", "maria.sokolova@streambox.ru", "STANDARD", 499.0, true);
            standard.addOption(new Option("Дополнительный экран", 99.0));
            standard.topUp(1000.0);
            billing.registerSubscription(standard.getEmail(), standard);

            FamilySubscription family = new FamilySubscription(
                    "Ольга Кузнецова", "family.kuznetsov@streambox.ru", "FAMILY", 700.0, 2);
            family.addOption(new Option("Отключение рекламы", 199.0));
            family.topUp(500.0);   // намеренно мало: ниже сработает InsufficientFundsException
            billing.registerSubscription(family.getEmail(), family);
        } catch (DuplicateSubscriptionException | PromoCodeExpiredException e) {
            System.out.println("  Не удалось наполнить базу: " + e.getMessage());
        }

        System.out.printf("Записей в базе: %d%n", billing.size());
        for (Map.Entry<String, Subscription> entry : billing.getDatabase().entrySet()) {
            Subscription subscription = entry.getValue();
            System.out.printf("  %-32s %-9s опций: %d, к оплате %.2f руб.%n",
                    entry.getKey(), subscription.getPlanName(),
                    subscription.getOptions().size(), subscription.calculateBillingPrice());
        }
        System.out.printf("Общая выручка по базе: %.2f руб.%n", billing.calculateTotalRevenue());
        System.out.print("Подписок по тарифам: ");
        System.out.println(billing.countGroupedByPlan());

        printHeader("2. СЦЕНАРИЙ 1 — УСПЕШНАЯ ОПЛАТА");
        try {
            double paid = billing.processPaymentByEmail("ivan.petrov@streambox.ru");
            System.out.printf("Списано: %.2f руб.%n", paid);
        } catch (SubscriptionNotFoundException | InsufficientFundsException e) {
            System.out.println("  Ошибка оплаты: " + e.getMessage());
        } finally {
            System.out.println("  Блок finally: транзакция закрыта, соединение с базой освобождено.");
        }

        printHeader("3. СЦЕНАРИЙ 2 — ПРОВЕРЯЕМОЕ ИСКЛЮЧЕНИЕ (Exception)");
        try {
            billing.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException e) {
            System.out.println("  Перехвачено SubscriptionNotFoundException:");
            System.out.println("    " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("  Перехвачено InsufficientFundsException: " + e.getMessage());
        }
        System.out.println("  Программа не завершилась аварийно и продолжает работу.");

        printHeader("4. СЦЕНАРИЙ 3 — НЕПРОВЕРЯЕМОЕ ИСКЛЮЧЕНИЕ (RuntimeException)");
        try {
            new UserSubscription("Тест Отрицательный", "negative@streambox.ru", "BASIC", -100.0, false);
        } catch (InvalidSubscriptionException e) {
            System.out.println("  Перехвачено InvalidSubscriptionException:");
            System.out.println("    " + e.getMessage());
        }

        printHeader("5. ОСТАЛЬНЫЕ ПРОВЕРКИ");

        // Проверяемое: повторная регистрация того же e-mail
        try {
            UserSubscription duplicate = new UserSubscription(
                    "Двойник Ивана", "ivan.petrov@streambox.ru", 299.0);
            billing.registerSubscription(duplicate.getEmail(), duplicate);
        } catch (DuplicateSubscriptionException e) {
            System.out.println("  DuplicateSubscriptionException: " + e.getMessage());
        }

        // Проверяемое: просроченный промокод
        try {
            UserSubscription client = new UserSubscription(
                    "Пётр Старый", "petr.old@streambox.ru", 399.0);
            client.applyPromoCode(new PromoCode("WINTER-2024", 20, LocalDate.of(2024, 12, 31)));
        } catch (PromoCodeExpiredException e) {
            System.out.println("  PromoCodeExpiredException: " + e.getMessage());
        }

        // Проверяемое: нехватка средств на лицевом счёте
        try {
            billing.processPaymentByEmail("family.kuznetsov@streambox.ru");
        } catch (SubscriptionNotFoundException e) {
            System.out.println("  SubscriptionNotFoundException: " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("  InsufficientFundsException: " + e.getMessage());
        }

        // Непроверяемое: некорректный промокод
        try {
            new PromoCode("ПРОМО КОД 2026", 150);
        } catch (InvalidPromoCodeException e) {
            System.out.println("  InvalidPromoCodeException: " + e.getMessage());
        }

        // Непроверяемое: некорректный адрес электронной почты
        try {
            new UserSubscription("Ошибка Адреса", "bad-email.streambox", 299.0);
        } catch (InvalidEmailException e) {
            System.out.println("  InvalidEmailException: " + e.getMessage());
        }

        // Стандартное исключение при попытке добавить null в список опций
        try {
            Subscription subscription = billing.findByEmail("maria.sokolova@streambox.ru");
            subscription.addOption(null);
        } catch (SubscriptionNotFoundException | IllegalArgumentException e) {
            System.out.println("  IllegalArgumentException: " + e.getMessage());
        }

        printHeader("6. ИТОГОВАЯ СТАТИСТИКА");
        Billing.printGlobalStats();
        System.out.println("Программа завершена штатно, без аварийного останова.");
    }

    /** Печать заголовка раздела. */
    private static void printHeader(String title) {
        System.out.println();
        System.out.println("-".repeat(56));
        System.out.println("  " + title);
        System.out.println("-".repeat(56));
    }
}

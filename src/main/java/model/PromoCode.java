package model;

import exceptions.InvalidPromoCodeException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Промокод со скидкой в процентах и ограниченным сроком действия.
 * <p>
 * Корректность кода проверяется регулярным выражением, поэтому объект
 * промокода не может существовать в некорректном состоянии: при нарушении
 * правил конструктор выбрасывает непроверяемое исключение
 * {@link InvalidPromoCodeException}.
 */
public class PromoCode {

    /** Допустимый формат кода: 3–20 латинских букв, цифр или дефисов. */
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,20}$");

    /** Минимально допустимая скидка, %. */
    private static final int MIN_DISCOUNT = 0;

    /** Максимально допустимая скидка, %. */
    private static final int MAX_DISCOUNT = 100;

    /** Код, который вводит клиент. */
    private final String code;

    /** Размер скидки в процентах. */
    private final int discountPercent;

    /** Дата, после которой промокод считается просроченным. */
    private final LocalDate expirationDate;

    /**
     * Полный конструктор.
     *
     * @param code            текст промокода
     * @param discountPercent скидка в процентах (0..100)
     * @param expirationDate  дата окончания действия промокода
     * @throws InvalidPromoCodeException если код или скидка некорректны
     */
    public PromoCode(String code, int discountPercent, LocalDate expirationDate) {
        if (code == null || code.isBlank()) {
            throw new InvalidPromoCodeException("Промокод не может быть пустым");
        }
        String normalized = code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new InvalidPromoCodeException(
                    "Промокод \"" + code + "\" содержит недопустимые символы "
                            + "(разрешены латинские буквы, цифры и дефис, длина 3–20)");
        }
        if (discountPercent < MIN_DISCOUNT || discountPercent > MAX_DISCOUNT) {
            throw new InvalidPromoCodeException(
                    "Некорректная скидка по промокоду " + normalized + ": " + discountPercent + "%");
        }
        if (expirationDate == null) {
            throw new InvalidPromoCodeException("Не указан срок действия промокода " + normalized);
        }
        this.code = normalized;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    /**
     * Сокращённый конструктор: промокод действует один месяц от текущей даты.
     * Реализован цепочкой конструкторов через {@code this(...)}.
     *
     * @param code            текст промокода
     * @param discountPercent скидка в процентах
     */
    public PromoCode(String code, int discountPercent) {
        this(code, discountPercent, LocalDate.now().plusMonths(1));
    }

    /**
     * Проверяет, истёк ли срок действия промокода.
     *
     * @return {@code true}, если промокод просрочен
     */
    public boolean isExpired() {
        return expirationDate.isBefore(LocalDate.now());
    }

    /**
     * Применяет скидку к переданной сумме.
     *
     * @param price сумма до скидки
     * @return сумма после применения скидки
     */
    public double applyTo(double price) {
        return price - price * discountPercent / 100.0;
    }

    public String getCode() {
        return code;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    @Override
    public String toString() {
        return "%s (-%d%%, действует до %s)".formatted(code, discountPercent, expirationDate);
    }
}

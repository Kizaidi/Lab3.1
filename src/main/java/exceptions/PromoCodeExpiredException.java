package exceptions;

/**
 * ПРОВЕРЯЕМОЕ (checked) исключение: наследуется от {@link Exception}.
 * <p>
 * Выбрасывается при попытке применить промокод, у которого истёк срок
 * действия (поле {@code expirationDate} типа {@link java.time.LocalDate}
 * класса {@code PromoCode} меньше текущей даты).
 */
public class PromoCodeExpiredException extends Exception {

    public PromoCodeExpiredException(String message) {
        super(message);
    }

    public PromoCodeExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}

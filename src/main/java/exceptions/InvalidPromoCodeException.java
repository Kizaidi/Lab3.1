package exceptions;

/**
 * НЕПРОВЕРЯЕМОЕ (unchecked) исключение: наследуется от {@link RuntimeException}.
 * <p>
 * Выбрасывается при создании промокода, если строка кода пуста, содержит
 * недопустимые символы (проверка выполняется регулярным выражением
 * {@code ^[A-Z0-9-]{3,20}$}) либо размер скидки выходит за разумные пределы
 * (меньше нуля или больше 100 %).
 */
public class InvalidPromoCodeException extends RuntimeException {

    public InvalidPromoCodeException(String message) {
        super(message);
    }

    public InvalidPromoCodeException(String message, Throwable cause) {
        super(message, cause);
    }
}

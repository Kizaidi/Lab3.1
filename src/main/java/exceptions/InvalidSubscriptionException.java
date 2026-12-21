package exceptions;

/**
 * НЕПРОВЕРЯЕМОЕ (unchecked) исключение: наследуется от {@link RuntimeException}.
 * <p>
 * Выбрасывается в конструкторах моделей, если базовая стоимость подписки
 * меньше или равна нулю либо имя владельца пустое. Такая ситуация означает
 * ошибку в коде программиста, а не ожидаемый сбой во время работы, поэтому
 * компилятор не требует обязательной обработки этого исключения.
 */
public class InvalidSubscriptionException extends RuntimeException {

    public InvalidSubscriptionException(String message) {
        super(message);
    }

    public InvalidSubscriptionException(String message, Throwable cause) {
        super(message, cause);
    }
}

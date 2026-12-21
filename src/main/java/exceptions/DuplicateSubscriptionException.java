package exceptions;

/**
 * ПРОВЕРЯЕМОЕ (checked) исключение: наследуется от {@link Exception}.
 * <p>
 * Выбрасывается при попытке зарегистрировать клиента с адресом электронной
 * почты, который уже присутствует в базе {@code HashMap}. Заставляет перед
 * вызовом {@code put()} проверять наличие ключа методом {@code containsKey()},
 * иначе новая запись молча затёрла бы существующую.
 */
public class DuplicateSubscriptionException extends Exception {

    public DuplicateSubscriptionException(String message) {
        super(message);
    }

    public DuplicateSubscriptionException(String message, Throwable cause) {
        super(message, cause);
    }
}

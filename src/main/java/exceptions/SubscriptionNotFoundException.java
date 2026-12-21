package exceptions;

/**
 * ПРОВЕРЯЕМОЕ (checked) исключение: наследуется от {@link Exception}.
 * <p>
 * Выбрасывается сервисным слоем при попытке найти или оплатить подписку,
 * которой нет в базе данных (HashMap). Отсутствие записи — штатная, ожидаемая
 * ситуация, поэтому компилятор обязывает вызывающий код обработать её
 * в блоке try-catch или объявить в сигнатуре через throws.
 */
public class SubscriptionNotFoundException extends Exception {

    public SubscriptionNotFoundException(String message) {
        super(message);
    }

    public SubscriptionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

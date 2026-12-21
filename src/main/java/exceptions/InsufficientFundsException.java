package exceptions;

/**
 * ПРОВЕРЯЕМОЕ (checked) исключение: наследуется от {@link Exception}.
 * <p>
 * Выбрасывается сервисом оплаты, если на лицевом счёте клиента недостаточно
 * средств для списания стоимости подписки. Нехватка денег — обычная ситуация
 * работающей биллинговой системы, а не ошибка программиста, поэтому исключение
 * сделано проверяемым: вызывающий код обязан предусмотреть реакцию на него.
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
    }
}

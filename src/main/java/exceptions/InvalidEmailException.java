package exceptions;

/**
 * НЕПРОВЕРЯЕМОЕ (unchecked) исключение: наследуется от {@link RuntimeException}.
 * <p>
 * Выбрасывается на этапе регистрации, если адрес электронной почты не проходит
 * базовую валидацию регулярным выражением: отсутствует символ «@», нет точки
 * в доменной части или доменная зона короче двух символов.
 */
public class InvalidEmailException extends RuntimeException {

    public InvalidEmailException(String message) {
        super(message);
    }

    public InvalidEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}

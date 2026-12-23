package kz.freelance.exception;

/** Неверно заполненные данные: пустые поля, плохой email, отрицательный бюджет. */
public class ValidationException extends PlatformException {

    public ValidationException(String message) {
        super(message);
    }
}

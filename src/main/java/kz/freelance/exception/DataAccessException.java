package kz.freelance.exception;

/** Ошибка базы данных. Хранит исходный SQLException как причину. */
public class DataAccessException extends PlatformException {

    public DataAccessException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage(), cause);
    }
}

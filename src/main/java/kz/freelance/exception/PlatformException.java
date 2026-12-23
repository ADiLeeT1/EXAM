package kz.freelance.exception;

/** Базовое проверяемое исключение приложения. Его текст показывается пользователю. */
public class PlatformException extends Exception {

    public PlatformException(String message) {
        super(message);
    }

    public PlatformException(String message, Throwable cause) {
        super(message, cause);
    }
}

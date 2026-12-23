package kz.freelance.exception;

/** Неверный вход или действие, которое запрещено для этой роли или чужой записи. */
public class AccessDeniedException extends PlatformException {

    public AccessDeniedException(String message) {
        super(message);
    }
}

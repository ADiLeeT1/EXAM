package kz.freelance.model;

public enum OrderStatus {
    OPEN("Открыт"),
    IN_PROGRESS("В работе"),
    CLOSED("Закрыт");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}

package kz.freelance.model;

public enum ApplicationStatus {
    PENDING("На рассмотрении"),
    ACCEPTED("Принят"),
    REJECTED("Отклонён");

    private final String title;

    ApplicationStatus(String title) {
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

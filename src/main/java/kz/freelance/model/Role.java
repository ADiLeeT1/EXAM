package kz.freelance.model;

public enum Role {
    CLIENT("Заказчик"),
    FREELANCER("Фрилансер");

    private final String title;

    Role(String title) {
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

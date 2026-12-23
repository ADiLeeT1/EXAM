package kz.freelance.model;

/**
 * Базовый аккаунт платформы. Общие данные любого пользователя,
 * а то, что зависит от роли, решают наследники.
 */
public abstract class Account {
    private int id;
    private final String fullName;
    private final String email;
    private final String passwordHash;

    protected Account(int id, String fullName, String email, String passwordHash) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public abstract Role getRole();

    public abstract boolean canPublishOrders();

    public abstract boolean canApplyToOrders();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    @Override
    public String toString() {
        return fullName + " (" + getRole().getTitle() + ")";
    }
}

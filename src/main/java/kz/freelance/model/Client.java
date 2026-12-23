package kz.freelance.model;

/** Заказчик: публикует заказы и выбирает исполнителей. */
public class Client extends Account {
    public static final int MAX_OPEN_ORDERS = 10;

    public Client(int id, String fullName, String email, String passwordHash) {
        super(id, fullName, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.CLIENT;
    }

    @Override
    public boolean canPublishOrders() {
        return true;
    }

    @Override
    public boolean canApplyToOrders() {
        return false;
    }
}

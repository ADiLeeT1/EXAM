package kz.freelance.model;

/** Заказ. Ссылается на готового заказчика, который существует и без заказа (агрегация). */
public class Order {
    private int id;
    private final Client client;
    private String title;
    private String description;
    private double budget;
    private OrderStatus status;

    public Order(int id, Client client, String title, String description, double budget, OrderStatus status) {
        this.id = id;
        this.client = client;
        this.title = title;
        this.description = description;
        this.budget = budget;
        this.status = status;
    }

    public boolean isOwnedBy(Account account) {
        return client.getId() == account.getId();
    }

    public boolean isOpen() {
        return status == OrderStatus.OPEN;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "№" + id + " «" + title + "»";
    }
}

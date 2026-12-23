package kz.freelance.model;

/** Отклик фрилансера на заказ. Связывает два независимых объекта (ассоциация). */
public class Application {
    private int id;
    private final Order order;
    private final Freelancer freelancer;
    private final String message;
    private ApplicationStatus status;

    public Application(int id, Order order, Freelancer freelancer, String message, ApplicationStatus status) {
        this.id = id;
        this.order = order;
        this.freelancer = freelancer;
        this.message = message;
        this.status = status;
    }

    public boolean isPending() {
        return status == ApplicationStatus.PENDING;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public Freelancer getFreelancer() {
        return freelancer;
    }

    public String getMessage() {
        return message;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}

package kz.freelance.model;

/** Фрилансер: откликается на заказы. Владеет своим профилем (композиция). */
public class Freelancer extends Account {
    private final FreelancerProfile profile;

    public Freelancer(int id, String fullName, String email, String passwordHash) {
        super(id, fullName, email, passwordHash);
        this.profile = new FreelancerProfile();
    }

    @Override
    public Role getRole() {
        return Role.FREELANCER;
    }

    @Override
    public boolean canPublishOrders() {
        return false;
    }

    @Override
    public boolean canApplyToOrders() {
        return true;
    }

    public FreelancerProfile getProfile() {
        return profile;
    }
}

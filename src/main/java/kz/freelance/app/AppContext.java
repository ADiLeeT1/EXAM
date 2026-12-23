package kz.freelance.app;

import kz.freelance.repository.AccountRepository;
import kz.freelance.repository.ApplicationRepository;
import kz.freelance.repository.JdbcAccountRepository;
import kz.freelance.repository.JdbcApplicationRepository;
import kz.freelance.repository.JdbcOrderRepository;
import kz.freelance.repository.OrderRepository;
import kz.freelance.service.ApplicationService;
import kz.freelance.service.AuthService;
import kz.freelance.service.FreelancerService;
import kz.freelance.service.OrderService;

/**
 * Единственное место, где выбираются конкретные классы репозиториев (принцип D из SOLID).
 * Сервисы получают только интерфейсы.
 */
public class AppContext {
    private final AuthService authService;
    private final OrderService orderService;
    private final ApplicationService applicationService;
    private final FreelancerService freelancerService;

    public AppContext() {
        AccountRepository accountRepository = new JdbcAccountRepository();
        OrderRepository orderRepository = new JdbcOrderRepository();
        ApplicationRepository applicationRepository = new JdbcApplicationRepository();

        this.authService = new AuthService(accountRepository);
        this.orderService = new OrderService(orderRepository);
        this.applicationService = new ApplicationService(applicationRepository, orderRepository);
        this.freelancerService = new FreelancerService(accountRepository);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public ApplicationService getApplicationService() {
        return applicationService;
    }

    public FreelancerService getFreelancerService() {
        return freelancerService;
    }
}

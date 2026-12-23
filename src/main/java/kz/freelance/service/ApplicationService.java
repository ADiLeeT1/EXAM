package kz.freelance.service;

import kz.freelance.exception.AccessDeniedException;
import kz.freelance.exception.PlatformException;
import kz.freelance.exception.ValidationException;
import kz.freelance.model.Account;
import kz.freelance.model.Application;
import kz.freelance.model.ApplicationStatus;
import kz.freelance.model.Freelancer;
import kz.freelance.model.Order;
import kz.freelance.model.OrderStatus;
import kz.freelance.repository.ApplicationRepository;
import kz.freelance.repository.OrderRepository;

import java.util.List;

/** Отклики: отправка, просмотр, принятие, отклонение и отзыв. */
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final OrderRepository orderRepository;

    public ApplicationService(ApplicationRepository applicationRepository, OrderRepository orderRepository) {
        this.applicationRepository = applicationRepository;
        this.orderRepository = orderRepository;
    }

    public void apply(Account author, int orderId, String message) throws PlatformException {
        if (!author.canApplyToOrders()) {
            throw new AccessDeniedException("Откликаться на заказы может только фрилансер");
        }
        if (message == null || message.isBlank()) {
            throw new ValidationException("Напишите сообщение заказчику");
        }
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new ValidationException("Заказ №" + orderId + " не найден");
        }
        if (!order.isOpen()) {
            throw new ValidationException("Заказ уже не принимает отклики");
        }
        if (applicationRepository.exists(orderId, author.getId())) {
            throw new ValidationException("Вы уже откликались на этот заказ");
        }
        Application application = new Application(0, order, (Freelancer) author, message.trim(),
                ApplicationStatus.PENDING);
        applicationRepository.save(application);
    }

    public List<Application> getApplicationsFor(Account viewer) throws PlatformException {
        if (viewer.canApplyToOrders()) {
            return applicationRepository.findByFreelancer(viewer.getId());
        }
        return applicationRepository.findByClient(viewer.getId());
    }

    public void accept(Account viewer, int applicationId) throws PlatformException {
        Application application = requireApplicationForClient(viewer, applicationId);
        applicationRepository.updateStatus(applicationId, ApplicationStatus.ACCEPTED);

        Order order = application.getOrder();
        order.setStatus(OrderStatus.IN_PROGRESS);
        orderRepository.update(order);

        for (Application other : applicationRepository.findByOrder(order.getId())) {
            if (other.getId() != applicationId && other.isPending()) {
                applicationRepository.updateStatus(other.getId(), ApplicationStatus.REJECTED);
            }
        }
    }

    public void reject(Account viewer, int applicationId) throws PlatformException {
        requireApplicationForClient(viewer, applicationId);
        applicationRepository.updateStatus(applicationId, ApplicationStatus.REJECTED);
    }

    public void withdraw(Account viewer, int applicationId) throws PlatformException {
        Application application = requireApplication(applicationId);
        if (application.getFreelancer().getId() != viewer.getId()) {
            throw new AccessDeniedException("Можно отозвать только свой отклик");
        }
        if (!application.isPending()) {
            throw new ValidationException("Отозвать можно только отклик на рассмотрении");
        }
        applicationRepository.delete(applicationId);
    }

    public int countPendingFor(Account viewer) throws PlatformException {
        int count = 0;
        for (Application application : getApplicationsFor(viewer)) {
            if (application.isPending()) {
                count++;
            }
        }
        return count;
    }

    private Application requireApplicationForClient(Account viewer, int applicationId) throws PlatformException {
        Application application = requireApplication(applicationId);
        if (!application.getOrder().isOwnedBy(viewer)) {
            throw new AccessDeniedException("Принимать и отклонять можно только отклики на свои заказы");
        }
        if (!application.isPending()) {
            throw new ValidationException("Этот отклик уже рассмотрен");
        }
        return application;
    }

    private Application requireApplication(int applicationId) throws PlatformException {
        Application application = applicationRepository.findById(applicationId);
        if (application == null) {
            throw new ValidationException("Отклик №" + applicationId + " не найден");
        }
        return application;
    }
}

package kz.freelance.service;

import kz.freelance.exception.AccessDeniedException;
import kz.freelance.exception.PlatformException;
import kz.freelance.exception.ValidationException;
import kz.freelance.model.Account;
import kz.freelance.model.Client;
import kz.freelance.model.Order;
import kz.freelance.model.OrderStatus;
import kz.freelance.repository.OrderRepository;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Заказы: поиск, создание, изменение, закрытие и удаление. */
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> findOrders(String text, OrderStatus status, Account onlyOwner) throws PlatformException {
        List<Order> orders = orderRepository.findAll();
        String query = text == null ? "" : text.trim().toLowerCase();
        Iterator<Order> iterator = orders.iterator();
        while (iterator.hasNext()) {
            Order order = iterator.next();
            boolean textMatches = order.getTitle().toLowerCase().contains(query)
                    || order.getDescription().toLowerCase().contains(query);
            boolean statusMatches = status == null || order.getStatus() == status;
            boolean ownerMatches = onlyOwner == null || order.isOwnedBy(onlyOwner);
            if (!textMatches || !statusMatches || !ownerMatches) {
                iterator.remove();
            }
        }
        return orders;
    }

    public Order createOrder(Account author, String title, String description, String budgetText)
            throws PlatformException {
        if (!author.canPublishOrders()) {
            throw new AccessDeniedException("Публиковать заказы может только заказчик");
        }
        double budget = parseBudget(budgetText);
        checkText(title, description);
        if (countOpenOrders(author) >= Client.MAX_OPEN_ORDERS) {
            throw new ValidationException("Можно держать не больше " + Client.MAX_OPEN_ORDERS + " открытых заказов");
        }
        Order order = new Order(0, (Client) author, title.trim(), description.trim(), budget, OrderStatus.OPEN);
        orderRepository.save(order);
        return order;
    }

    public void updateOrder(Account editor, int orderId, String title, String description, String budgetText)
            throws PlatformException {
        Order order = requireOwnOrder(editor, orderId);
        double budget = parseBudget(budgetText);
        checkText(title, description);
        order.setTitle(title.trim());
        order.setDescription(description.trim());
        order.setBudget(budget);
        orderRepository.update(order);
    }

    public void changeStatus(Account editor, int orderId, OrderStatus status) throws PlatformException {
        Order order = requireOwnOrder(editor, orderId);
        order.setStatus(status);
        orderRepository.update(order);
    }

    public void deleteOrder(Account editor, int orderId) throws PlatformException {
        requireOwnOrder(editor, orderId);
        orderRepository.delete(orderId);
    }

    public Order findById(int orderId) throws PlatformException {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new ValidationException("Заказ №" + orderId + " не найден");
        }
        return order;
    }

    public Map<OrderStatus, Integer> countByStatus() throws PlatformException {
        Map<OrderStatus, Integer> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, 0);
        }
        for (Order order : orderRepository.findAll()) {
            counts.put(order.getStatus(), counts.get(order.getStatus()) + 1);
        }
        return counts;
    }

    private Order requireOwnOrder(Account editor, int orderId) throws PlatformException {
        Order order = findById(orderId);
        if (!order.isOwnedBy(editor)) {
            throw new AccessDeniedException("Можно изменять только свои заказы");
        }
        return order;
    }

    private int countOpenOrders(Account author) throws PlatformException {
        int count = 0;
        List<Order> orders = orderRepository.findAll();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).isOwnedBy(author) && orders.get(i).isOpen()) {
                count++;
            }
        }
        return count;
    }

    private double parseBudget(String budgetText) throws ValidationException {
        try {
            double budget = Double.parseDouble(budgetText.trim().replace(" ", "").replace(",", "."));
            if (budget <= 0) {
                throw new ValidationException("Бюджет должен быть больше нуля");
            }
            return budget;
        } catch (NumberFormatException e) {
            throw new ValidationException("Бюджет должен быть числом, например 150000");
        }
    }

    private void checkText(String title, String description) throws ValidationException {
        if (title.isBlank() || description.isBlank()) {
            throw new ValidationException("Заполните название и описание заказа");
        }
        if (title.trim().length() > 180) {
            throw new ValidationException("Название не длиннее 180 символов");
        }
    }
}

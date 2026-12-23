package kz.freelance.thread;

import kz.freelance.config.DatabaseManager;
import kz.freelance.exception.PlatformException;
import kz.freelance.model.Account;
import kz.freelance.model.OrderStatus;
import kz.freelance.service.ApplicationService;
import kz.freelance.service.OrderService;

import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.function.Consumer;

/** Фоновый поток: раз в 15 секунд считает показатели платформы для строки состояния. */
public class StatusMonitor implements Runnable {
    private static final long INTERVAL_MS = 15_000;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final OrderService orderService;
    private final ApplicationService applicationService;
    private final Account viewer;
    private final Consumer<String> statusListener;
    private volatile boolean running = true;

    public StatusMonitor(OrderService orderService, ApplicationService applicationService,
                         Account viewer, Consumer<String> statusListener) {
        this.orderService = orderService;
        this.applicationService = applicationService;
        this.viewer = viewer;
        this.statusListener = statusListener;
    }

    @Override
    public void run() {
        while (running) {
            String text = collectStatus();
            SwingUtilities.invokeLater(() -> statusListener.accept(text));
            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                running = false;
            }
        }
    }

    public void stop() {
        running = false;
    }

    private String collectStatus() {
        try {
            Map<OrderStatus, Integer> counts = orderService.countByStatus();
            return "Открыто: " + counts.get(OrderStatus.OPEN)
                    + "   •   В работе: " + counts.get(OrderStatus.IN_PROGRESS)
                    + "   •   Закрыто: " + counts.get(OrderStatus.CLOSED)
                    + "   •   Откликов на рассмотрении: " + applicationService.countPendingFor(viewer)
                    + "   •   База: " + DatabaseManager.getInstance().getDatabaseName()
                    + "   •   обновлено " + LocalTime.now().format(TIME);
        } catch (PlatformException e) {
            return "Нет связи с базой: " + e.getMessage();
        }
    }
}

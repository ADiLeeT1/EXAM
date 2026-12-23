package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.model.Account;
import kz.freelance.model.Order;
import kz.freelance.model.OrderStatus;
import kz.freelance.service.OrderService;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Вкладка «Заказы»: поиск, фильтры и действия в зависимости от роли. */
public class OrdersPanel extends BasePanel {
    private static final String ALL_STATUSES = "Все статусы";

    private final OrderService orderService;
    private final DefaultTableModel model =
            UiTheme.tableModel("№", "Название", "Описание", "Бюджет", "Статус", "Заказчик");
    private final JTable table = UiTheme.table(model);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Object> statusBox = new JComboBox<>();
    private final JCheckBox onlyMineBox = new JCheckBox("Только мои");
    private final JLabel countLabel = UiTheme.hint(" ");

    public OrdersPanel(AppContext context, Account user) {
        super(context, user);
        this.orderService = context.getOrderService();

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setCellRenderer(TableRenderers.money());
        table.getColumnModel().getColumn(4).setCellRenderer(TableRenderers.status());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        add(createFilterBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createActionBar(), BorderLayout.SOUTH);
    }

    private JPanel createFilterBar() {
        statusBox.setPrototypeDisplayValue(ALL_STATUSES + "    ");
        statusBox.addItem(ALL_STATUSES);
        for (OrderStatus status : OrderStatus.values()) {
            statusBox.addItem(status);
        }
        JButton findButton = UiTheme.secondaryButton("Найти");
        findButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        statusBox.addActionListener(e -> refresh());
        onlyMineBox.addActionListener(e -> refresh());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(UiTheme.sectionTitle("Заказы"));
        bar.add(new JLabel("   Поиск:"));
        bar.add(searchField);
        bar.add(statusBox);
        if (user.canPublishOrders()) {
            bar.add(onlyMineBox);
        }
        bar.add(findButton);
        bar.add(countLabel);
        return bar;
    }

    private JPanel createActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        if (user.canPublishOrders()) {
            JButton create = UiTheme.primaryButton("Новый заказ");
            JButton edit = UiTheme.secondaryButton("Изменить");
            JButton close = UiTheme.secondaryButton("Закрыть заказ");
            JButton reopen = UiTheme.secondaryButton("Открыть снова");
            JButton delete = UiTheme.dangerButton("Удалить");
            create.addActionListener(e -> createOrder());
            edit.addActionListener(e -> editOrder());
            close.addActionListener(e -> changeStatus(OrderStatus.CLOSED, "Заказ закрыт"));
            reopen.addActionListener(e -> changeStatus(OrderStatus.OPEN, "Заказ снова открыт"));
            delete.addActionListener(e -> deleteOrder());
            bar.add(create);
            bar.add(edit);
            bar.add(close);
            bar.add(reopen);
            bar.add(delete);
        }
        if (user.canApplyToOrders()) {
            JButton apply = UiTheme.primaryButton("Откликнуться");
            apply.addActionListener(e -> applyToOrder());
            bar.add(apply);
        }
        bar.add(UiTheme.hint("   Двойной щелчок по строке — подробности заказа"));
        return bar;
    }

    @Override
    public void refresh() {
        String text = searchField.getText();
        Object selected = statusBox.getSelectedItem();
        OrderStatus status = selected instanceof OrderStatus ? (OrderStatus) selected : null;
        Account owner = onlyMineBox.isSelected() ? user : null;
        runInBackground(() -> orderService.findOrders(text, status, owner), this::showOrders);
    }

    private void showOrders(List<Order> orders) {
        model.setRowCount(0);
        for (Order order : orders) {
            model.addRow(new Object[]{order.getId(), order.getTitle(), order.getDescription(),
                    order.getBudget(), order.getStatus(), order.getClient().getFullName()});
        }
        countLabel.setText("   Найдено: " + orders.size());
    }

    private void createOrder() {
        String[] values = OrderFormDialog.show(this, "Новый заказ", null);
        if (values != null) {
            runAction(() -> orderService.createOrder(user, values[0], values[1], values[2]), "Заказ опубликован");
        }
    }

    private void editOrder() {
        int id = selectedId(table);
        if (id < 0) {
            return;
        }
        runInBackground(() -> orderService.findById(id), order -> {
            String[] values = OrderFormDialog.show(this, "Изменить заказ №" + id, order);
            if (values != null) {
                runAction(() -> orderService.updateOrder(user, id, values[0], values[1], values[2]), "Заказ изменён");
            }
        });
    }

    private void changeStatus(OrderStatus status, String successMessage) {
        int id = selectedId(table);
        if (id >= 0) {
            runAction(() -> orderService.changeStatus(user, id, status), successMessage);
        }
    }

    private void deleteOrder() {
        int id = selectedId(table);
        if (id < 0) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить заказ №" + id + " вместе с откликами?",
                "Подтверждение", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            runAction(() -> orderService.deleteOrder(user, id), "Заказ удалён");
        }
    }

    private void applyToOrder() {
        int id = selectedId(table);
        if (id < 0) {
            return;
        }
        String message = JOptionPane.showInputDialog(this,
                "Коротко напишите заказчику, почему вы подходите:", "Отклик на заказ №" + id,
                JOptionPane.QUESTION_MESSAGE);
        if (message != null) {
            runAction(() -> context.getApplicationService().apply(user, id, message), "Отклик отправлен");
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        JTextArea text = new JTextArea(model.getValueAt(modelRow, 2).toString(), 6, 36);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(text),
                "Заказ №" + model.getValueAt(modelRow, 0) + " — " + model.getValueAt(modelRow, 1),
                JOptionPane.INFORMATION_MESSAGE);
    }
}

package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.model.Account;
import kz.freelance.model.Application;
import kz.freelance.service.ApplicationService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/** Вкладка «Отклики»: заказчик видит отклики на свои заказы, фрилансер — свои отклики. */
public class ApplicationsPanel extends BasePanel {
    private final ApplicationService applicationService;
    private final DefaultTableModel model =
            UiTheme.tableModel("№", "Заказ", "Фрилансер", "Сообщение", "Статус");
    private final JTable table = UiTheme.table(model);

    public ApplicationsPanel(AppContext context, Account user) {
        super(context, user);
        this.applicationService = context.getApplicationService();

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setCellRenderer(TableRenderers.status());

        String title = user.canPublishOrders() ? "Отклики на мои заказы" : "Мои отклики";
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(UiTheme.sectionTitle(title));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createActionBar(), BorderLayout.SOUTH);
    }

    private JPanel createActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        if (user.canPublishOrders()) {
            JButton accept = UiTheme.primaryButton("Принять");
            JButton reject = UiTheme.dangerButton("Отклонить");
            accept.addActionListener(e -> accept());
            reject.addActionListener(e -> reject());
            bar.add(accept);
            bar.add(reject);
            bar.add(UiTheme.hint("   При принятии заказ переходит «В работу», остальные отклики отклоняются"));
        } else {
            JButton withdraw = UiTheme.dangerButton("Отозвать отклик");
            withdraw.addActionListener(e -> withdraw());
            bar.add(withdraw);
        }
        return bar;
    }

    @Override
    public void refresh() {
        runInBackground(() -> applicationService.getApplicationsFor(user), this::showApplications);
    }

    private void showApplications(List<Application> applications) {
        model.setRowCount(0);
        for (Application application : applications) {
            model.addRow(new Object[]{application.getId(), application.getOrder().toString(),
                    application.getFreelancer().getFullName(), application.getMessage(), application.getStatus()});
        }
    }

    private void accept() {
        int id = selectedId(table);
        if (id >= 0) {
            runAction(() -> applicationService.accept(user, id), "Исполнитель выбран, заказ в работе");
        }
    }

    private void reject() {
        int id = selectedId(table);
        if (id >= 0) {
            runAction(() -> applicationService.reject(user, id), "Отклик отклонён");
        }
    }

    private void withdraw() {
        int id = selectedId(table);
        if (id >= 0) {
            runAction(() -> applicationService.withdraw(user, id), "Отклик отозван");
        }
    }
}

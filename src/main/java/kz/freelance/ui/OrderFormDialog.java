package kz.freelance.ui;

import kz.freelance.model.Order;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

/** Форма создания и редактирования заказа. Только собирает поля, проверку делает сервис. */
public final class OrderFormDialog {

    private OrderFormDialog() {
    }

    /** Возвращает {название, описание, бюджет} или null, если нажали «Отмена». */
    public static String[] show(Component parent, String title, Order order) {
        JTextField titleField = new JTextField(28);
        JTextArea descriptionArea = new JTextArea(5, 28);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JTextField budgetField = new JTextField(12);

        if (order != null) {
            titleField.setText(order.getTitle());
            descriptionArea.setText(order.getDescription());
            budgetField.setText(String.valueOf(Math.round(order.getBudget())));
        }

        JPanel fields = new JPanel(new GridLayout(0, 1, 4, 4));
        fields.add(new JLabel("Название заказа"));
        fields.add(titleField);
        fields.add(new JLabel("Бюджет, ₸"));
        fields.add(budgetField);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(fields, BorderLayout.NORTH);
        panel.add(new JLabel("Описание задачи"), BorderLayout.CENTER);
        panel.add(new JScrollPane(descriptionArea), BorderLayout.SOUTH);

        int answer = JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[]{titleField.getText(), descriptionArea.getText(), budgetField.getText()};
    }
}

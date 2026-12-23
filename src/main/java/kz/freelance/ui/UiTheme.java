package kz.freelance.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** Цвета, шрифты и готовые элементы, чтобы все окна выглядели одинаково. */
public final class UiTheme {
    public static final Color NAVY = new Color(15, 23, 42);
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_LIGHT = new Color(147, 197, 253);
    public static final Color BACKGROUND = new Color(241, 245, 249);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color DANGER = new Color(220, 38, 38);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 15);
    public static final Font TEXT_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private UiTheme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Nimbus есть в любом JDK; если нет — останется стандартная тема
        }
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", new Color(30, 64, 175));
        UIManager.put("nimbusFocus", PRIMARY_LIGHT);
        UIManager.put("nimbusSelectionBackground", PRIMARY);
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        UIManager.put("defaultFont", TEXT_FONT);
        UIManager.put("OptionPane.okButtonText", "ОК");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.messageDialogTitle", "Сообщение");
        UIManager.put("OptionPane.inputDialogTitle", "Ввод");
        UIManager.put("OptionPane.titleText", "Выберите действие");
    }

    public static JButton primaryButton(String text) {
        return button(text, PRIMARY);
    }

    public static JButton dangerButton(String text) {
        return button(text, DANGER);
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JButton button(String text, Color color) {
        JButton button = secondaryButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        return button;
    }

    public static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(NAVY);
        return label;
    }

    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    public static Border padding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }
}

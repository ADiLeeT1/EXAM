package kz.freelance.ui;

import kz.freelance.model.ApplicationStatus;
import kz.freelance.model.OrderStatus;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;

/** Отрисовка ячеек: цветные статусы и суммы в тенге. */
public final class TableRenderers {
    private static final NumberFormat MONEY = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-KZ"));

    private TableRenderers() {
    }

    public static DefaultTableCellRenderer money() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number ? MONEY.format(value) + " ₸" : "");
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        return renderer;
    }

    public static DefaultTableCellRenderer status() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                setFont(getFont().deriveFont(Font.BOLD));
                if (!selected) {
                    setForeground(colorFor(value));
                }
                return cell;
            }
        };
    }

    private static Color colorFor(Object status) {
        if (status == OrderStatus.OPEN || status == ApplicationStatus.ACCEPTED) {
            return UiTheme.SUCCESS;
        }
        if (status == OrderStatus.IN_PROGRESS || status == ApplicationStatus.PENDING) {
            return UiTheme.WARNING;
        }
        if (status == ApplicationStatus.REJECTED) {
            return UiTheme.DANGER;
        }
        return UiTheme.MUTED;
    }
}

package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.exception.PlatformException;
import kz.freelance.model.Account;
import kz.freelance.thread.BackgroundTask;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.util.function.Consumer;

/** Общая основа вкладок: фоновые запросы, сообщения и выбор строки таблицы. */
public abstract class BasePanel extends JPanel implements Refreshable {

    protected interface Action {
        void run() throws Exception;
    }

    protected final AppContext context;
    protected final Account user;

    protected BasePanel(AppContext context, Account user) {
        super(new BorderLayout(10, 10));
        this.context = context;
        this.user = user;
        setBorder(UiTheme.padding(14));
    }

    protected <T> void runInBackground(BackgroundTask.Work<T> work, Consumer<T> onSuccess) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        BackgroundTask.execute(work, result -> {
            setCursor(Cursor.getDefaultCursor());
            onSuccess.accept(result);
        }, error -> {
            setCursor(Cursor.getDefaultCursor());
            showError(error);
        });
    }

    protected void runAction(Action action, String successMessage) {
        runInBackground(() -> {
            action.run();
            return null;
        }, ignored -> {
            showInfo(successMessage);
            refresh();
        });
    }

    protected int selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите строку в таблице", "Подсказка",
                    JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showError(Exception error) {
        String title = error instanceof PlatformException ? "Не получилось" : "Ошибка";
        JOptionPane.showMessageDialog(this, error.getMessage(), title, JOptionPane.WARNING_MESSAGE);
    }
}

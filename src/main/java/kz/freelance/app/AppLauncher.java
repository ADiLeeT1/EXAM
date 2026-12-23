package kz.freelance.app;

import kz.freelance.config.DatabaseConfig;
import kz.freelance.config.DatabaseManager;
import kz.freelance.config.MySqlDialect;
import kz.freelance.config.SqlDialect;
import kz.freelance.config.SqliteDialect;
import kz.freelance.thread.BackgroundTask;
import kz.freelance.ui.LoginFrame;
import kz.freelance.ui.SplashWindow;

import javax.swing.JOptionPane;
import java.util.function.Consumer;

/** Запуск: подключение к FreeDB, а при неудаче — предложение перейти на локальную SQLite. */
public class AppLauncher {
    private final DatabaseConfig config = DatabaseConfig.load();
    private final SplashWindow splash = new SplashWindow();

    public void start() {
        splash.setVisible(true);
        if (config.isLocalOnly()) {
            connectLocal();
        } else {
            connectRemote();
        }
    }

    private void connectRemote() {
        splash.setMessage("Подключение к FreeDB…");
        SqlDialect dialect = new MySqlDialect(config.getRemoteUrl(), config.getRemoteUser(), config.getRemotePassword());
        connect(dialect, this::offerLocalDatabase);
    }

    private void connectLocal() {
        splash.setMessage("Открываем локальную базу…");
        connect(new SqliteDialect(config.getLocalFile()), this::showFatalError);
    }

    private void connect(SqlDialect dialect, Consumer<Exception> onError) {
        BackgroundTask.execute(() -> {
            DatabaseManager.getInstance().connect(dialect);
            return null;
        }, ignored -> openLogin(), onError);
    }

    private void offerLocalDatabase(Exception error) {
        splash.setVisible(false);
        String message = "<html><body style='width: 380px'>"
                + "<b>Не удалось подключиться к FreeDB.</b><br>"
                + "Причина: " + shorten(error.getMessage()) + "<br><br>"
                + "Запустить приложение с локальной базой SQLite?<br>"
                + "Данные будут храниться в файле " + config.getLocalFile() + ".</body></html>";
        int answer = JOptionPane.showConfirmDialog(null, message, "FreeDB недоступна",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            splash.setVisible(true);
            connectLocal();
        } else {
            System.exit(0);
        }
    }

    private String shorten(String text) {
        String safe = text == null ? "" : text.replace("<", "&lt;").replace(">", "&gt;");
        return safe.length() > 180 ? safe.substring(0, 180) + "…" : safe;
    }

    private void showFatalError(Exception error) {
        splash.dispose();
        JOptionPane.showMessageDialog(null, error.getMessage(), "Ошибка запуска", JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }

    private void openLogin() {
        splash.dispose();
        new LoginFrame(new AppContext()).setVisible(true);
    }
}

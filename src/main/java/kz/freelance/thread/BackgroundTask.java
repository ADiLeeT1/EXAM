package kz.freelance.thread;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * Выполняет запрос к базе в отдельном потоке, чтобы окно не зависало,
 * а результат передаёт обратно в поток интерфейса (EDT).
 */
public class BackgroundTask<T> implements Runnable {

    public interface Work<T> {
        T run() throws Exception;
    }

    private final Work<T> work;
    private final Consumer<T> onSuccess;
    private final Consumer<Exception> onError;

    private BackgroundTask(Work<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        this.work = work;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    public static <T> void execute(Work<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        Thread thread = new Thread(new BackgroundTask<>(work, onSuccess, onError), "db-task");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run() {
        try {
            T result = work.run();
            SwingUtilities.invokeLater(() -> onSuccess.accept(result));
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> onError.accept(e));
        }
    }
}

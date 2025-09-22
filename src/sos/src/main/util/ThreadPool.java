package util;
import javafx.concurrent.Task;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPool {
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public static void run(Task<?> task) {
        executor.submit(task);
    }

    public static void shutdown() {
        executor.shutdown();
    }
}

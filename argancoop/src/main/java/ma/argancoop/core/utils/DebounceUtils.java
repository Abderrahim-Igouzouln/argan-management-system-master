package ma.argancoop.core.utils;

import javafx.application.Platform;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class DebounceUtils {

    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(
                    r -> { Thread t = new Thread(r, "debounce"); t.setDaemon(true); return t; });
    private ScheduledFuture<?> pending;

    public void debounce(long delayMs, Runnable task) {
        if (pending != null && !pending.isDone()) pending.cancel(false);
        pending = scheduler.schedule(() ->
                Platform.runLater(task), delayMs, TimeUnit.MILLISECONDS);
    }
}

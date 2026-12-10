package ma.argancoop.core.async;

import javafx.application.Platform;
import javafx.concurrent.Task;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class FxTask<T> extends Task<T> {

    private final Supplier<T> backgroundWork;
    private final Consumer<T> onSuccess;
    private final Consumer<Throwable> onError;

    public FxTask(Supplier<T> backgroundWork, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        this.backgroundWork = backgroundWork;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected T call() {
        return backgroundWork.get();
    }

    @Override
    protected void succeeded() {
        super.succeeded();
        Platform.runLater(() -> onSuccess.accept(getValue()));
    }

    @Override
    protected void failed() {
        super.failed();
        Platform.runLater(() -> onError.accept(getException()));
    }
}

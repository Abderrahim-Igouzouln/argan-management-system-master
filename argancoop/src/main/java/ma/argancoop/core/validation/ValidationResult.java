package ma.argancoop.core.validation;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

@Getter
public class ValidationResult<T> {

    private final T value;
    private final List<String> errors;
    private final boolean success;

    private ValidationResult(T value, List<String> errors) {
        this.value = value;
        this.errors = Collections.unmodifiableList(errors);
        this.success = errors.isEmpty();
    }

    public static <T> ValidationResult<T> success(T value) {
        return new ValidationResult<>(value, List.of());
    }

    public static <T> ValidationResult<T> failure(List<String> errors) {
        return new ValidationResult<>(null, errors);
    }

    public static <T> ValidationResult<T> failure(String error) {
        return new ValidationResult<>(null, List.of(error));
    }

    public T getOrThrow() {
        if (!success) {
            throw new ValidationException(errors);
        }
        return value;
    }

    public T getOrDefault(Supplier<T> defaultSupplier) {
        return success ? value : defaultSupplier.get();
    }

    public static class ValidationException extends RuntimeException {
        public ValidationException(List<String> errors) {
            super("Validation failed: " + String.join("; ", errors));
        }
    }
}

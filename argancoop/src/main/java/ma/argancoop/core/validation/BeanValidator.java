package ma.argancoop.core.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BeanValidator {

    private final Validator validator;

    public <T> ValidationResult<T> validate(T object) {
        var violations = validator.validate(object);
        if (violations.isEmpty()) {
            return ValidationResult.success(object);
        }
        List<String> errors = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.toList());
        return ValidationResult.failure(errors);
    }

    public <T> T validateOrThrow(T object) {
        return validate(object).getOrThrow();
    }
}

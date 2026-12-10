package ma.argancoop.core.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BeanValidatorTest {

    private Validator validator;
    private BeanValidator beanValidator;

    @BeforeEach
    void setUp() {
        validator = mock(Validator.class);
        beanValidator = new BeanValidator(validator);
    }

    private ConstraintViolation<Object> createViolation(String field, String message) {
        Path p = new Path() {
            @Override public String toString() { return field; }
            @Override public Iterator<Path.Node> iterator() { return java.util.List.<Path.Node>of().iterator(); }
        };
        return new ConstraintViolation<>() {
            @Override public String getMessage() { return message; }
            @Override public String getMessageTemplate() { return message; }
            @Override public Object getRootBean() { return null; }
            @Override public Class<Object> getRootBeanClass() { return Object.class; }
            @Override public Object getLeafBean() { return null; }
            @Override public Object[] getExecutableParameters() { return new Object[0]; }
            @Override public Object getExecutableReturnValue() { return null; }
            @Override public Path getPropertyPath() { return p; }
            @Override public Object getInvalidValue() { return null; }
            @Override public ConstraintDescriptor<?> getConstraintDescriptor() { return null; }
            @Override public <U> U unwrap(Class<U> type) { return null; }
        };
    }

    @Test
    void validate_withValidObject_shouldReturnSuccess() {
        when(validator.validate(any())).thenReturn(Set.of());
        assertThat(beanValidator.validate(new Object()).isSuccess()).isTrue();
    }

    @Test
    void validate_withInvalidObject_shouldReturnFailureWithErrors() {
        when(validator.validate(any())).thenReturn(Set.of(createViolation("fieldName", "must not be null")));
        var result = beanValidator.validate(new Object());
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrors()).containsExactly("fieldName: must not be null");
    }

    @Test
    void validate_withMultipleViolations_shouldReturnAllErrors() {
        when(validator.validate(any())).thenReturn(Set.of(
                createViolation("name", "must not be blank"),
                createViolation("email", "must be a valid email")
        ));
        var result = beanValidator.validate(new Object());
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrors()).containsExactlyInAnyOrder(
                "name: must not be blank", "email: must be a valid email"
        );
    }

    @Test
    void validateOrThrow_withValidObject_shouldReturnObject() {
        Object obj = new Object();
        when(validator.validate(any())).thenReturn(Set.of());
        assertThat(beanValidator.validateOrThrow(obj)).isSameAs(obj);
    }

    @Test
    void validateOrThrow_withInvalidObject_shouldThrow() {
        when(validator.validate(any())).thenReturn(Set.of(createViolation("field", "invalid")));
        assertThrows(ValidationResult.ValidationException.class,
                () -> beanValidator.validateOrThrow(new Object()));
    }
}

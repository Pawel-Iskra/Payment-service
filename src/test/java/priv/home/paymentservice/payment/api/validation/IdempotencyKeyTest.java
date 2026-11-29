package priv.home.paymentservice.payment.api.validation;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class IdempotencyKeyTest {

    private static class TestClass {
        public void testParameterAnnotation(@ValidIdempotencyKey String idempotencyKey) {
        }
    }

    private static final RandomStringUtils RANDOM_STRING_UTILS = RandomStringUtils.secure();
    private static final String IDEMPOTENCY_KEY_VIOLATION_MESSAGE =
            "idempotency-key must start with a letter and contain 2-128 allowed characters";

    private Validator validator;
    private ValidatorFactory validatorFactory;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }


    @ParameterizedTest
    @MethodSource("invalidIdempotencyKeys")
    public void shouldReturnViolationForInvalidIdempotencyKey(String invalidIdempotencyKey) throws NoSuchMethodException {
        // given
        Method method = TestClass.class.getMethod("testParameterAnnotation", String.class);

        // when
        Set<ConstraintViolation<TestClass>> violations = validator.forExecutables().validateParameters(
                new TestClass(),
                method,
                new Object[]{invalidIdempotencyKey}
        );

        // then
        assertThat(violations)
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getPropertyPath().toString()).isEqualTo("testParameterAnnotation.idempotencyKey");
                    assertThat(violation.getMessage()).isEqualTo(IDEMPOTENCY_KEY_VIOLATION_MESSAGE);
                });
    }

    @ParameterizedTest
    @MethodSource("validIdempotencyKeys")
    public void shouldReturnNoViolationForValidIdempotencyKey(String validIdempotencyKey) throws NoSuchMethodException {
        // given
        Method method = TestClass.class.getMethod("testParameterAnnotation", String.class);

        // when
        Set<ConstraintViolation<TestClass>> violations = validator.forExecutables().validateParameters(
                new TestClass(),
                method,
                new Object[]{validIdempotencyKey}
        );

        // then
        assertThat(violations).isEmpty();
    }


    private static Stream<String> invalidIdempotencyKeys() {
        return Stream.of("",
                " ",
                "\t",
                "123",
                "a",
                "1ddfg",
                "-011",
                "4&5",
                "d-124%",
                "b" + RANDOM_STRING_UTILS.nextAlphanumeric(128)
        );
    }

    private static Stream<String> validIdempotencyKeys() {
        return Stream.of("ab",
                "a-1",
                "abc-123",
                "x-123",
                "aa",
                "ddfg",
                "K-1234567890._:",
                "b" + RANDOM_STRING_UTILS.nextAlphanumeric(127)
        );
    }
}

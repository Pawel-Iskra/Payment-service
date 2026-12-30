package priv.home.paymentservice.payment.exception;

import lombok.Getter;
import priv.home.paymentservice.payment.application.validation.PaymentValidationError;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class PaymentRequestValidatorException extends RuntimeException {

    private final List<PaymentValidationError> errors;

    public PaymentRequestValidatorException(List<PaymentValidationError> errors) {
        super("Payment request validation failed: " +
                errors.stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", ")));
        this.errors = List.copyOf(errors);
    }

}

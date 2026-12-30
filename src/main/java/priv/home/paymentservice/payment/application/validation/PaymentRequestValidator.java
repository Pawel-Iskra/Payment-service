package priv.home.paymentservice.payment.application.validation;

import org.springframework.stereotype.Component;
import priv.home.paymentservice.payment.api.dto.CreatePaymentRequest;
import priv.home.paymentservice.payment.exception.PaymentRequestValidatorException;

import java.util.ArrayList;
import java.util.List;

@Component
public class PaymentRequestValidator {

    public void validateCurrencyAndIban(CreatePaymentRequest createPaymentRequest) {
        List<PaymentValidationError> errors = new ArrayList<>();

        if (!IbanValidator.isIbanValid(createPaymentRequest.debtorRequest().debtorIban())) {
            errors.add(PaymentValidationError.INVALID_DEBTOR_IBAN);
        }
        if (!IbanValidator.isIbanValid(createPaymentRequest.creditorRequest().creditorIban())) {
            errors.add(PaymentValidationError.INVALID_CREDITOR_IBAN);
        }
        if (!CurrencyValidator.isCurrencyValid(createPaymentRequest.currency())) {
            errors.add(PaymentValidationError.UNSUPPORTED_CURRENCY);
        }

        if (!errors.isEmpty()) {
            throw new PaymentRequestValidatorException(errors);
        }
    }


}

package priv.home.paymentservice.payment.application.validation;

import org.springframework.stereotype.Component;
import priv.home.paymentservice.payment.api.dto.CreatePaymentRequest;

@Component
public class PaymentRequestValidator {

    // todo: currencyValidator iso4217


    public boolean isRequestValid(CreatePaymentRequest createPaymentRequest){
        boolean debtorIban = IbanValidator.isIbanValid(createPaymentRequest.debtorRequest().debtorIban());
        boolean creditorIban = IbanValidator.isIbanValid(createPaymentRequest.creditorRequest().creditorIban());


        return true;
    }


}

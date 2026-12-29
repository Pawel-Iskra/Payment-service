package priv.home.paymentservice.payment.application.validation;


import org.apache.commons.validator.routines.IBANValidator;

public final class IbanValidator {

    private static final IBANValidator IBAN_VALIDATOR = IBANValidator.getInstance();


    public static boolean isIbanValid(String iban) {
        if (iban == null || iban.isBlank()) {
            return false;
        }
        return IBAN_VALIDATOR.isValid(iban);
    }

    private IbanValidator(){
    }
}

package priv.home.paymentservice.payment.application.validation;

import priv.home.paymentservice.payment.currency.CurrencyCatalog;

public final class CurrencyValidator {

    public static boolean isCurrencyValid(String currency) {
        if (currency == null || currency.isEmpty()) {
            return false;
        }
        return CurrencyCatalog.getValidCurrencies().contains(currency);
    }

    private CurrencyValidator() {
    }
}

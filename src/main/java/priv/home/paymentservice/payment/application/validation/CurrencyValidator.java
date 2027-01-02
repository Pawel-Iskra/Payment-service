package priv.home.paymentservice.payment.application.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import priv.home.paymentservice.currency.CurrencyCatalog;

@Component
@RequiredArgsConstructor
public final class CurrencyValidator {

    private final CurrencyCatalog currencyCatalog;


    public boolean isCurrencyValid(String currency) {
        if (currency == null || currency.isEmpty()) {
            return false;
        }
        return currencyCatalog.getValidCurrencies().contains(currency);
    }

}
// todo test ?

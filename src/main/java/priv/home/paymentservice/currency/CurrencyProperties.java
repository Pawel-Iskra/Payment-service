package priv.home.paymentservice.currency;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Validated
@ConfigurationProperties(prefix = "payment-service.currency")
public record CurrencyProperties(
        Set<String> unsupported,
        Set<String> requiredCurrencies
) {

    public CurrencyProperties {
        unsupported = unsupported == null ? Set.of() : Set.copyOf(unsupported);
        requiredCurrencies = requiredCurrencies == null ? Set.of() : Set.copyOf(requiredCurrencies);

        if (unsupported.stream().anyMatch(code -> !code.matches("[A-Z]{3}"))
                || requiredCurrencies.stream().anyMatch(code -> !code.matches("[A-Z]{3}"))) {
            throw new IllegalArgumentException("Invalid currency code from properties!");
        }
    }
}
// todo test

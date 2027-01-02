package priv.home.paymentservice.currency;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CurrencyCatalog {

    private final CurrencyProperties currencyProperties;
    private final AtomicReference<Set<String>> validCurrencies;


    public CurrencyCatalog(CurrencyProperties currencyProperties) {
        this.currencyProperties = currencyProperties;
        this.validCurrencies = new AtomicReference<>(getInitialValidCurrencies());
    }


    public Set<String> getValidCurrencies() {
        return validCurrencies.get();
    }

    public void update(Set<String> newCurrencies) {
        if (newCurrencies == null || newCurrencies.isEmpty()) {
            throw new IllegalStateException("Passed currencies are empty");
        }

        boolean containsInvalidCurrency = newCurrencies
                .stream()
                .anyMatch(currency -> currency == null || !currency.matches("[A-Z]{3}"));
        if (containsInvalidCurrency) {
            throw new IllegalStateException("Currencies are not valid. Passed currencies: %s"
                    .formatted(newCurrencies)
            );
        }

        Set<String> unsupportedCurrencies = currencyProperties.unsupported();
        Set<String> updatedCurrencies = newCurrencies.stream()
                .filter(currency -> !unsupportedCurrencies.contains(currency))
                .collect(Collectors.toUnmodifiableSet());
        Set<String> requiredCurrencies = currencyProperties.requiredCurrencies();
        if (!updatedCurrencies.containsAll(requiredCurrencies)) {
            throw new IllegalStateException("Currency catalog after update does not contain required currencies." +
                    " Passed currencies: %s, required currencies: %s".formatted(newCurrencies, requiredCurrencies)
            );
        }

        Set<String> currentValidCurrencies = validCurrencies.get();
        List<String> addedCurrencies = updatedCurrencies.stream()
                .filter(currency -> !currentValidCurrencies.contains(currency))
                .sorted()
                .toList();
        List<String> removedCurrencies = currentValidCurrencies.stream()
                .filter(currency -> !updatedCurrencies.contains(currency))
                .sorted()
                .toList();
        validCurrencies.set(updatedCurrencies);

        log.info("""
                        Currency catalog successfully updated.
                        Removed currencies = {}.
                        Added currencies = {}.
                        Current valid currencies = {}""",
                removedCurrencies,
                addedCurrencies,
                updatedCurrencies.stream().sorted().toList());
    }


    // ISO 4217 List One snapshot: for day 2026-12-30
    private static final Set<String> ISO_4217_CURRENCIES_SNAPSHOT = Set.of(
            "AED", "AFN", "ALL", "AMD", "AOA", "ARS", "AUD", "AWG", "AZN", "BAM",
            "BBD", "BDT", "BHD", "BIF", "BMD", "BND", "BOB", "BOV", "BRL", "BSD",
            "BTN", "BWP", "BYN", "BZD", "CAD", "CDF", "CHE", "CHF", "CHW", "CLF",
            "CLP", "CNY", "COP", "COU", "CRC", "CUP", "CVE", "CZK", "DJF", "DKK",
            "DOP", "DZD", "EGP", "ERN", "ETB", "EUR", "FJD", "FKP", "GBP", "GEL",
            "GHS", "GIP", "GMD", "GNF", "GTQ", "GYD", "HKD", "HNL", "HTG", "HUF",
            "IDR", "ILS", "INR", "IQD", "IRR", "ISK", "JMD", "JOD", "JPY", "KES",
            "KGS", "KHR", "KMF", "KPW", "KRW", "KWD", "KYD", "KZT", "LAK", "LBP",
            "LKR", "LRD", "LSL", "LYD", "MAD", "MDL", "MGA", "MKD", "MMK", "MNT",
            "MOP", "MRU", "MUR", "MVR", "MWK", "MXN", "MXV", "MYR", "MZN", "NAD",
            "NGN", "NIO", "NOK", "NPR", "NZD", "OMR", "PAB", "PEN", "PGK", "PHP",
            "PKR", "PLN", "PYG", "QAR", "RON", "RSD", "RUB", "RWF", "SAR", "SBD",
            "SCR", "SDG", "SEK", "SGD", "SHP", "SLE", "SOS", "SRD", "SSP", "STN",
            "SVC", "SYP", "SZL", "THB", "TJS", "TMT", "TND", "TOP", "TRY", "TTD",
            "TWD", "TZS", "UAH", "UGX", "USD", "USN", "UYI", "UYU", "UYW", "UZS",
            "VED", "VES", "VND", "VUV", "WST", "XAD", "XAF", "XAG", "XAU", "XBA",
            "XBB", "XBC", "XBD", "XCD", "XCG", "XDR", "XOF", "XPD", "XPF", "XPT",
            "XSU", "XTS", "XUA", "XXX", "YER", "ZAR", "ZMW", "ZWG"
    );

    private Set<String> getInitialValidCurrencies() {
        Set<String> requiredCurrencies = currencyProperties.requiredCurrencies();
        Set<String> unsupportedCurrencies = currencyProperties.unsupported();

        Set<String> initialValidCurrencies = ISO_4217_CURRENCIES_SNAPSHOT.stream()
                .filter(currency -> !unsupportedCurrencies.contains(currency))
                .collect(Collectors.toUnmodifiableSet());
        if (!initialValidCurrencies.containsAll(requiredCurrencies)) {
            Set<String> missingCurrencies = requiredCurrencies.stream()
                    .filter(currency -> !initialValidCurrencies.contains(currency))
                    .collect(Collectors.toSet());
            throw new IllegalStateException("Initial valid currencies does not contain required currencies." +
                    " Missing currencies: %s".formatted(missingCurrencies));
        }
        log.info("Initial valid currencies: {}", initialValidCurrencies);
        return initialValidCurrencies;
    }
}

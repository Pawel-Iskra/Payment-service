package priv.home.paymentservice.currency;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CurrencyCatalog {


    private final AtomicReference<Set<String>> validCurrencies = new AtomicReference<>(INITIAL_VALID_CURRENCIES);


    public Set<String> getValidCurrencies() {
        return validCurrencies.get();
    }

    public void update(Set<String> newCurrencies) {
        if (newCurrencies == null || newCurrencies.isEmpty()) {
            log.error("Passed currencies are empty");
            return;
        }

        Set<String> updatedCurrencies = newCurrencies.stream()
                        .filter(currency -> !UNSUPPORTED_CURRENCIES.contains(currency))
                        .collect(Collectors.toUnmodifiableSet());
        if(updatedCurrencies.isEmpty()){
            log.error("New catalog after update is empty. Passed currencies: {}", newCurrencies);
            return;
        }


        // ??

    }


    // ISO 4217 List One snapshot: for day 2026-12-30
    private static final Set<String> ISO_4217_CURRENCIES = Set.of(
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

    private static final Set<String> UNSUPPORTED_CURRENCIES = Set.of(
            "BOV", "CHE", "CHW", "CLF", "COU", "MXV", "USN", "UYI", "UYW", "XAG",
            "XAU", "XPD", "XPT", "XBA", "XBB", "XBC", "XBD", "XAD", "XDR", "XSU",
            "XUA", "XTS", "XXX"
    );

    private static final Set<String> INITIAL_VALID_CURRENCIES = ISO_4217_CURRENCIES.stream()
            .filter(currency -> !UNSUPPORTED_CURRENCIES.contains(currency))
            .collect(Collectors.toUnmodifiableSet());

}

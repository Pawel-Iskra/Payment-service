package priv.home.paymentservice.currency;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrencyCatalogUpdater {

    /*
    https://api.frankfurter.dev/v2/currencies
    https://www.six-group.com/dam/download/financial-information/data-center/iso-currrency/lists/list-one.xml
     */

    private final SixCurrencyDataProvider sixCurrencyDataProvider;

    

    @Async
    public void updateCurrencies() {
        try {
            String listOneXmlString = sixCurrencyDataProvider.downloadCurrencyList();
            System.out.println("listOneXmlString = " + listOneXmlString);
            // download + parse + update
        } catch (Exception exception) {
            log.error("Failed to update currency catalog from SIX. Keeping existing snapshot.", exception);
        }
    }

}

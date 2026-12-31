package priv.home.paymentservice.currency;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrencyCatalogUpdater {

    /*
    https://api.frankfurter.dev/v2/currencies
    https://www.six-group.com/dam/download/financial-information/data-center/iso-currrency/lists/list-one.xml
     */

    private final SixCurrencyDataProvider sixCurrencyDataProvider;


    public void updateCurrencies(){
        String retrievedXml = sixCurrencyDataProvider.downloadCurrencyList();
        System.out.println("retrievedXml = " + retrievedXml);
    }

}

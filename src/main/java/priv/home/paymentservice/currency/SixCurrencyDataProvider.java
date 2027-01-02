package priv.home.paymentservice.currency;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SixCurrencyDataProvider {

    private static final String CURRENCY_LIST_URL =
            "https://www.six-group.com/dam/download/financial-information/data-center/iso-currrency/lists/list-one.xml";

    private final RestClient restClient;


    public SixCurrencyDataProvider(RestClient.Builder restClient) {
        this.restClient = restClient.build();
    }


    public String downloadCurrencyList(){
        return restClient.get()
                .uri(CURRENCY_LIST_URL)
                .retrieve()
                .body(String.class);
    }

}

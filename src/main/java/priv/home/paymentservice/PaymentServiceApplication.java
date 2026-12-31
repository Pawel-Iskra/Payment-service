package priv.home.paymentservice;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import priv.home.paymentservice.currency.CurrencyCatalogUpdater;

@EnableScheduling
@ConfigurationPropertiesScan
@SpringBootApplication
@RequiredArgsConstructor
public class PaymentServiceApplication {

    private final CurrencyCatalogUpdater currencyCatalogUpdater;


    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }


    @Bean
    CommandLineRunner downloadCurrencies() {
        return args -> currencyCatalogUpdater.updateCurrencies();
    }
    // try to update currencies catalog at app start
    // commandLineRunner starts at context start and before application start
    // TODO: async


}

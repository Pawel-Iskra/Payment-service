package priv.home.paymentservice.faultinjection;

import org.junit.jupiter.api.Test;

public class KafkaConnectionInterruptionFaultInjectionTest {

    // PostgreSQL container
    // Kafka container
    // Toxiproxy to control communication app <--> Kafka


    @Test
    public void test() {
        /*
            1. createPayment (check payment, check outbox)
            2. cut Kafka connection
            3. start publishing (check event not published, check attemptCount etc)
            4. restore Kafka connection
            5. publisher should retry
            6. verify outbox table, consumer 
         */


    }
}

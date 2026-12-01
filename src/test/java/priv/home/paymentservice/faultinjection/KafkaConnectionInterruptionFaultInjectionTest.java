package priv.home.paymentservice.faultinjection;

import eu.rekawek.toxiproxy.Proxy;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import priv.home.paymentservice.e2e.E2ETestPostgresContainerConfig;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

@ActiveProfiles(profiles = {"local"})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {"spring.kafka.listener.auto-startup=false"})
@Import({FaultInjectionTestInfrastructureConfig.class, E2ETestPostgresContainerConfig.class, FaultInjectionTestKafkaConfig.class})
public class KafkaConnectionInterruptionFaultInjectionTest {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    @Autowired
    private Proxy kafkaProxy;
    @Autowired
    private KafkaProducer<String, String> producer;
    @Autowired
    private KafkaConsumer<String, String> consumer;
    @Autowired
    private NewTopic topic;


    @Test
    //shouldFailToSendWhenKafkaConnectionIsInterruptedAndRecoverAfterwards
    public void shouldPassInfrastructureTest() throws ExecutionException, InterruptedException, IOException {
        // 1. disable kafkaProxy (toxiproxy to kafka)
        // 2. try to send message and assert that is thrown ExecutionException/TimeoutException
        // 3. enable kafkaProxy
        // 4. try to send message and assert that message is delivered

        try {
            producer.partitionsFor(topic.name()); // to make producer load topic metadata
            consumer.subscribe(List.of(topic.name()));
            await()
                    .atMost(Duration.ofSeconds(5))
                    .until(() -> {
                        consumer.poll(Duration.ofMillis(200));
                        return !consumer.assignment().isEmpty();
                    });

            kafkaProxy.disable();
            assertThat(kafkaProxy.isEnabled()).isFalse();
            assertThatThrownBy(() -> producer.send(
                            new ProducerRecord<>(topic.name(), "failure-key", "failure-message"))
                    .get(6, TimeUnit.SECONDS))
                    .isInstanceOf(ExecutionException.class)
                    .hasCauseInstanceOf(org.apache.kafka.common.errors.TimeoutException.class);

            kafkaProxy.enable();
            assertThat(kafkaProxy.isEnabled()).isTrue();
            producer.send(new ProducerRecord<>(topic.name(), "test-key", "test-message")).get();
            ConsumerRecord<String, String> received = await()
                    .atMost(Duration.ofSeconds(10))
                    .until(
                            () -> {
                                var records = consumer.poll(Duration.ofMillis(200));
                                return records.isEmpty() ? null : records.iterator().next();
                            },
                            record -> record != null
                    );
            assertThat(received).isNotNull();
            assertThat(received.value()).isEqualTo("test-message");
        } finally {
            kafkaProxy.enable();
        }
    }

    @Test
    public void shouldProperlyHandlePaymentCreationFlowDespiteKafkaDown() {
        // given

        // when

        // then
    }

      /*
            1. createPayment (check payment, check outbox)
            2. cut Kafka connection
            3. start publishing (check event not published, check attemptCount etc)
            4. restore Kafka connection
            5. publisher should retry
            6. verify outbox table, consumer
         */
}

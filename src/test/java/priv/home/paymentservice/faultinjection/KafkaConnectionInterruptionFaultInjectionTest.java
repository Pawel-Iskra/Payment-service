package priv.home.paymentservice.faultinjection;

import eu.rekawek.toxiproxy.Proxy;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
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


@Tag("fault-injection")
@ActiveProfiles("local")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.kafka.listener.auto-startup=true",
        "payment-service.outbox.publisher.publishing-mode=CONCURRENT",
        "payment-service.kafka-topic=fault-injection-topic",
        "payment-service.outbox.publisher.lease-duration=PT5S",
        "spring.kafka.producer.properties[request.timeout.ms]=1000",
        "spring.kafka.producer.properties[delivery.timeout.ms]=3000",
        "spring.kafka.producer.properties[linger.ms]=0"
})
@Import({
        FaultInjectionTestInfrastructureConfig.class,
        E2ETestPostgresContainerConfig.class,
        FaultInjectionTestKafkaConfig.class
})
public class KafkaConnectionInterruptionFaultInjectionTest {
    /*
        Infrastructure for fault-injection tests is configured and verified.
        Test to check correctness of the infrastructure is done and passed.

        The initial plan was to simulate a temporary Kafka connection outage during normal payment processing,
        then verify that failed event publications are retried and all events are eventually delivered.
        After first tries I decided to carry out this test with JMeter.

        Anyway, I decided still to merge the prepared infrastructure and its test to main branch.
        Maybe in the future I will come up to other test ideas to use this infrastructure.
        This test class is marked as group "fault-injection" and excluded from standard pipeline maven clean verify.

        Fault-injection tests are available to run with PowerShell command:
        ./mvnw clean verify '-Dskip.surefire.tests=true' '-DskipITs=false' '-Dexcluded.test.groups=' '-Dincluded.test.groups=fault-injection' '-Djacoco.skip=true'
    */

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
    public void shouldPassFaultInjectionInfrastructureTest() throws ExecutionException, InterruptedException, IOException {
        // should Fail To Send When Kafka Connection Is Interrupted And Recover Afterwards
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
            assertThat(received.key()).isEqualTo("test-key");
        } finally {
            kafkaProxy.enable();
        }
    }


}
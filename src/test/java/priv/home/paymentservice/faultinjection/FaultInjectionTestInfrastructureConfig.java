package priv.home.paymentservice.faultinjection;

import eu.rekawek.toxiproxy.Proxy;
import eu.rekawek.toxiproxy.ToxiproxyClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.Network;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.toxiproxy.ToxiproxyContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;


@TestConfiguration(proxyBeanMethods = false)
public class FaultInjectionTestInfrastructureConfig {

    private static final String KAFKA_IMAGE = "apache/kafka:4.1.1";
    private static final String TOXIPROXY_IMAGE = "ghcr.io/shopify/toxiproxy:2.12.0";

    private static final int KAFKA_LISTENER_PORT = 19092;
    private static final int TOXIPROXY_PORT = 8666;


    @Bean(destroyMethod = "close")
    Network faultINjectionNetwork() {
        return Network.newNetwork();
    } // isolated docker network for fault-injection containers


    @Bean(initMethod = "start", destroyMethod = "stop")
    ToxiproxyContainer toxiproxyContainer(Network network) {
        return new ToxiproxyContainer(DockerImageName.parse(TOXIPROXY_IMAGE))
                .withNetwork(network);
    } // toxiproxy inside network, injected by spring while start


    @Bean(initMethod = "start", destroyMethod = "stop")
    KafkaContainer faultInjectionKafkaContainer(Network network, ToxiproxyContainer toxiproxyContainer) {
        return new KafkaContainer(DockerImageName.parse(KAFKA_IMAGE))
                .withNetwork(network)
                .withListener("kafka:" + KAFKA_LISTENER_PORT,
                        () -> toxiproxyContainer.getHost() + ":" + toxiproxyContainer.getMappedPort(TOXIPROXY_PORT));
    } // kafka broker inside network, additional listener advertising the Toxiproxy address


    @Bean
    Proxy kafkaProxy(ToxiproxyContainer toxiproxyContainer, KafkaContainer kafkaContainer) throws IOException {
        ToxiproxyClient client = new ToxiproxyClient(
                toxiproxyContainer.getHost(), toxiproxyContainer.getControlPort());
        return client.createProxy(
                "kafka",
                "0.0.0.0:" + TOXIPROXY_PORT,
                "kafka:" + KAFKA_LISTENER_PORT);
    } // proxy to redirect traffic from toxiproxy to kafka listener


    @Bean
    DynamicPropertyRegistrar kafkaDynamicProperties(ToxiproxyContainer toxiproxyContainer, Proxy kafkaProxy) {
        return registry -> registry.add(
                "spring.kafka.bootstrap-servers",
                () -> toxiproxyContainer.getHost() + ":" + toxiproxyContainer.getMappedPort(TOXIPROXY_PORT));
    } // register toxiproxy address as kafka bootstrap server

}

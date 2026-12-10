package fr.iot.stationmeteo.mqtt;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.event.MqttConnectionFailedEvent;
import org.springframework.integration.mqtt.event.MqttSubscribedEvent;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

/**
 * Etape 3 : client MQTT (Spring Integration) abonne aux topics de telemesure.
 */
@Configuration
public class MqttConfig {

    private static final Logger log = LoggerFactory.getLogger(MqttConfig.class);

    private final ConsoleMqtt consoleMqtt;

    public MqttConfig(ConsoleMqtt consoleMqtt) {
        this.consoleMqtt = consoleMqtt;
    }

    @Value("${mqtt.url}")
    private String url;

    @Value("${mqtt.client-id}")
    private String clientId;

    @Value("${mqtt.topic}")
    private String topic;

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{url});
        options.setAutomaticReconnect(true);
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MqttPahoMessageDrivenChannelAdapter mqttInbound(MqttPahoClientFactory factory) {
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(clientId, factory, topic);
        adapter.setQos(1);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler mqttHandler(TelemesureService telemesureService) {
        return (Message<?> message) -> telemesureService.traiter(
                (String) message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC),
                message.getPayload().toString());
    }

    @EventListener
    public void onSubscribed(MqttSubscribedEvent event) {
        consoleMqtt.setConnecte(true);
        log.info("Connexion reussie au broker MQTT {} : {}", url, event.getMessage());
    }

    @EventListener
    public void onConnectionFailed(MqttConnectionFailedEvent event) {
        consoleMqtt.setConnecte(false);
        log.error("Echec de connexion au broker MQTT {} : {}", url, event.getCause().getMessage());
    }
}

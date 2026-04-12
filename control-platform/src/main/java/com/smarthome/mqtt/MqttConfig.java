package com.smarthome.mqtt;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.support.MessageBuilder;

import jakarta.annotation.PostConstruct;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;

@Configuration
public class MqttConfig {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.broker.client-id}")
    private String clientId;

    @Value("${mqtt.broker.username}")
    private String username;

    @Value("${mqtt.broker.password}")
    private String password;

    private MessageChannel mqttOutputChannel;

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        String resolvedBroker = resolveBroker(brokerUrl);
        options.setServerURIs(new String[]{resolvedBroker});
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(60);
        options.setKeepAliveInterval(60);
        options.setMaxReconnectDelay(30000);
        options.setMqttVersion(MqttConnectOptions.MQTT_VERSION_3_1_1);
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel mqttOutputChannel() {
        DirectChannel channel = new DirectChannel();
        this.mqttOutputChannel = channel;
        return channel;
    }

    @Bean
    public MessageProducer inbound() {
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(clientId + "_in",
                        mqttClientFactory(),
                        "smart/home/status/#",
                        "smart/home/device/create");
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(1);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutputChannel")
    public MessageHandler mqttOutbound() {
        MqttPahoMessageHandler messageHandler =
                new MqttPahoMessageHandler(clientId + "_out", mqttClientFactory());
        messageHandler.setAsync(true);
        messageHandler.setDefaultTopic("smart/home/control");
        return messageHandler;
    }

    @PostConstruct
    public void init() {
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                if (mqttOutputChannel != null) {
                    Message<String> message = MessageBuilder.withPayload("{\"type\":\"heartbeat\"}")
                            .setHeader("mqtt_topic", "smart/home/control/heartbeat")
                            .build();
                    mqttOutputChannel.send(message);
                }
            } catch (Exception e) {
                System.err.println("MQTT outbound initialization failed: " + e.getMessage());
            }
        }).start();
    }

    private String resolveBroker(String broker) {
        if (broker == null || broker.isBlank()) {
            return broker;
        }
        try {
            URI uri = new URI(broker);
            String host = uri.getHost();
            if (host == null) {
                return broker;
            }
            if (!isAutoHost(host)) {
                return broker;
            }
            String localIp = findLocalIpv4();
            if (localIp == null) {
                return broker;
            }
            URI replaced = new URI(
                uri.getScheme(),
                uri.getUserInfo(),
                localIp,
                uri.getPort(),
                uri.getPath(),
                uri.getQuery(),
                uri.getFragment()
            );
            return replaced.toString();
        } catch (URISyntaxException e) {
            return broker;
        }
    }

    private boolean isAutoHost(String host) {
        return "auto".equalsIgnoreCase(host)
            || "localhost".equalsIgnoreCase(host)
            || "127.0.0.1".equals(host);
    }

    private String findLocalIpv4() {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                    continue;
                }
                for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                    if (address instanceof Inet4Address
                        && !address.isLoopbackAddress()
                        && address.isSiteLocalAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                    continue;
                }
                for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            return null;
        }
        return null;
    }
}

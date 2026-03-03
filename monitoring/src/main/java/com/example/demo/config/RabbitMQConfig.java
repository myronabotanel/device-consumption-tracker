package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class RabbitMQConfig {

    // coada masuratori device simulator
    public static final String MEASUREMENTS_QUEUE = "device.measurements.queue";

    // sincronizare
    public static final String SYNC_EXCHANGE = "synchronization.fanout";


    public static final String MONITORING_SYNC_QUEUE = "monitoring.sync.queue";

    // notificari catre websocket-service
    public static final String WEBSOCKET_EXCHANGE = "websocket.notifications.exchange";
    public static final String ROUTING_MEASUREMENT = "measurement.update";
    public static final String ROUTING_ALERT = "overconsumption.alert";

    // === FLUXUL 1: Colectare masuratori (Point-to-Point) ===

    /**
     * Coada din care consumă instanța curentă (implicit device.measurements.queue,
     * dar pentru load-balancing se setează ingest-X).
     */
    @Bean
    public Queue ingestQueue(@Value("${ingest.queue:" + MEASUREMENTS_QUEUE + "}") String ingestQueueName) {
        return new Queue(ingestQueueName, true);
    }

    // === FLUXUL 2: Sincronizare (Fanout) ===

    @Bean
    public FanoutExchange syncFanoutExchange() {
        return new FanoutExchange(SYNC_EXCHANGE, true, false);
    }

    // 2️⃣ Coada consumatorului Monitoring Service
    @Bean
    public Queue monitoringSyncQueue() {
        return new Queue(MONITORING_SYNC_QUEUE, true);
    }

    // 3️⃣ Legătura (Binding) de la Exchange la coada Monitoring
    @Bean
    public Binding monitoringSyncBinding(Queue monitoringSyncQueue, FanoutExchange syncFanoutExchange) {
        return BindingBuilder.bind(monitoringSyncQueue).to(syncFanoutExchange);
    }

    @Bean
    public TopicExchange websocketNotificationsExchange() {
        return new TopicExchange(WEBSOCKET_EXCHANGE, true, false);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        return template;
    }
}

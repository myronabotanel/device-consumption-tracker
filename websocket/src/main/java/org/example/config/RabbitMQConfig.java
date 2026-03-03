package org.example.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    public static final String NOTIFICATIONS_EXCHANGE = "websocket.notifications.exchange";
    public static final String MEASUREMENT_QUEUE = "websocket.measurement.queue";
    public static final String ALERT_QUEUE = "websocket.alert.queue";
    public static final String ROUTING_MEASUREMENT = "measurement.update";
    public static final String ROUTING_ALERT = "overconsumption.alert";

    @Bean
    public TopicExchange notificationsExchange() {
        return new TopicExchange(NOTIFICATIONS_EXCHANGE, true, false);
    }

    @Bean
    public Queue measurementQueue() {
        return new Queue(MEASUREMENT_QUEUE, true);
    }

    @Bean
    public Queue alertQueue() {
        return new Queue(ALERT_QUEUE, true);
    }

    @Bean
    public Binding measurementBinding(Queue measurementQueue, TopicExchange notificationsExchange) {
        return BindingBuilder.bind(measurementQueue).to(notificationsExchange).with(ROUTING_MEASUREMENT);
    }

    @Bean
    public Binding alertBinding(Queue alertQueue, TopicExchange notificationsExchange) {
        return BindingBuilder.bind(alertQueue).to(notificationsExchange).with(ROUTING_ALERT);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        return factory;
    }
}

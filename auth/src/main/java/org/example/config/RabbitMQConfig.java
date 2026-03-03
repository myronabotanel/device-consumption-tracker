package org.example.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String SYNC_EXCHANGE = "synchronization.fanout";
    public static final String AUTH_SYNC_QUEUE = "auth.sync.queue";

    // 📱 Coada pentru comenzi DEVICE
    public static final String DEVICE_COMMAND_QUEUE = "device.command.queue";

    // 👤 Coada pentru comenzi USER
    public static final String USER_COMMAND_QUEUE = "user.command.queue";

    @Bean
    public FanoutExchange syncFanoutExchange() {
        return new FanoutExchange(SYNC_EXCHANGE, true, false);
    }

    @Bean
    public Queue authSyncQueue() {
        return new Queue(AUTH_SYNC_QUEUE, true);
    }

    @Bean
    public Binding authSyncBinding(Queue authSyncQueue, FanoutExchange syncFanoutExchange) {
        return BindingBuilder.bind(authSyncQueue).to(syncFanoutExchange);
    }

    @Bean
    public Queue deviceCommandQueue() {
        return new Queue(DEVICE_COMMAND_QUEUE, true);
    }
 
    @Bean
    public Queue userCommandQueue() {
        return new Queue(USER_COMMAND_QUEUE, true);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        template.setReplyTimeout(10000); // 10 secunde
        return template;
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
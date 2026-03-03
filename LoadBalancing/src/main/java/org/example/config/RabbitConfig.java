package org.example.config;

import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.stream.IntStream;

@Configuration
public class RabbitConfig {

    public static final String INPUT_QUEUE = "device.measurements.queue";
    public static final String INGEST_PREFIX = "ingest-";

    @Value("${lb.buckets:3}")
    private int buckets;

    @Bean
    public Queue inputQueue() {
        return new Queue(INPUT_QUEUE, true);
    }

    /**
     * Declară cozi ingest-0 ... ingest-(N-1) pentru replicile de monitoring.
     */
    @Bean
    public Declarables ingestQueues() {
        List<Queue> queues = IntStream.range(0, buckets)
                .mapToObj(i -> new Queue(INGEST_PREFIX + i, true))
                .toList();
        return new Declarables(queues);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}

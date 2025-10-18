package com.healthcare.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${notification.queue}")
    private String doctorAssignedQueueName;

    @Value("${notification.exchange}")
    private String doctorAssignedExchangeName;

    @Value("${notification.routingkey}")
    private String doctorAssignedRoutingKey;

    @Bean
    public Queue doctorAssignedQueue() {
        return new Queue(doctorAssignedQueueName, true);
    }

    @Bean
    public TopicExchange doctorAssignedExchange() {
        return new TopicExchange(doctorAssignedExchangeName);
    }

    @Bean
    public Binding doctorAssignedBinding(Queue doctorAssignedQueue, TopicExchange doctorAssignedExchange) {
        return BindingBuilder.bind(doctorAssignedQueue)
                             .to(doctorAssignedExchange)
                             .with(doctorAssignedRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
}

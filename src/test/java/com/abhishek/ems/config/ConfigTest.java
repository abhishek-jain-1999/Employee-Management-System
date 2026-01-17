package com.abhishek.ems.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class ConfigTest {

    private final RabbitMQConfig rabbitMQConfig = new RabbitMQConfig();
    private final AsyncConfig asyncConfig = new AsyncConfig();

    @Test
    void rabbitMQConfigBeans_ShouldNotBeNull() {
        assertNotNull(rabbitMQConfig.employeeExchange());
        assertNotNull(rabbitMQConfig.leaveExchange());
        assertNotNull(rabbitMQConfig.deadLetterExchange());
        assertNotNull(rabbitMQConfig.newEmployeeQueue());
        assertNotNull(rabbitMQConfig.leaveStatusQueue());
        assertNotNull(rabbitMQConfig.newEmployeeDLQ());
        assertNotNull(rabbitMQConfig.leaveStatusDLQ());

        assertNotNull(rabbitMQConfig.newEmployeeBinding());
        assertNotNull(rabbitMQConfig.leaveStatusBinding());
        assertNotNull(rabbitMQConfig.newEmployeeDLQBinding());
        assertNotNull(rabbitMQConfig.leaveStatusDLQBinding());

        assertNotNull(rabbitMQConfig.jsonMessageConverter());

        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        assertNotNull(rabbitMQConfig.rabbitTemplate(connectionFactory));
        assertNotNull(rabbitMQConfig.rabbitListenerContainerFactory(connectionFactory));
    }

    @Test
    void asyncConfigExecutor_ShouldNotBeNull() {
        assertNotNull(asyncConfig.notificationExecutor());
    }
}

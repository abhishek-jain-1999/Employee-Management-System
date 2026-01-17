package com.abhishek.ems.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

@Configuration
public class RabbitMQConfig {

    public static final String EMPLOYEE_EXCHANGE = "ems.employee.exchange";
    public static final String LEAVE_EXCHANGE = "ems.leave.exchange";

    public static final String NEW_EMPLOYEE_QUEUE = "ems.new.employee.queue";
    public static final String LEAVE_STATUS_QUEUE = "ems.leave.status.queue";

    public static final String NEW_EMPLOYEE_ROUTING_KEY = "employee.new";
    public static final String LEAVE_STATUS_ROUTING_KEY = "leave.status.change";

    public static final String DLQ_EXCHANGE = "ems.dlq.exchange";
    public static final String NEW_EMPLOYEE_DLQ = "ems.new.employee.dlq";
    public static final String LEAVE_STATUS_DLQ = "ems.leave.status.dlq";

    @Bean
    public TopicExchange employeeExchange() {
        return new TopicExchange(EMPLOYEE_EXCHANGE);
    }

    @Bean
    public TopicExchange leaveExchange() {
        return new TopicExchange(LEAVE_EXCHANGE);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLQ_EXCHANGE);
    }

    @Bean
    public Queue newEmployeeQueue() {
        return QueueBuilder.durable(NEW_EMPLOYEE_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "employee.new.dlq")
                .build();
    }

    @Bean
    public Queue leaveStatusQueue() {
        return QueueBuilder.durable(LEAVE_STATUS_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "leave.status.dlq")
                .build();
    }

    @Bean
    public Queue newEmployeeDLQ() {
        return new Queue(NEW_EMPLOYEE_DLQ, true);
    }

    @Bean
    public Queue leaveStatusDLQ() {
        return new Queue(LEAVE_STATUS_DLQ, true);
    }

    @Bean
    public Binding newEmployeeBinding() {
        return BindingBuilder
                .bind(newEmployeeQueue())
                .to(employeeExchange())
                .with(NEW_EMPLOYEE_ROUTING_KEY);
    }

    @Bean
    public Binding leaveStatusBinding() {
        return BindingBuilder
                .bind(leaveStatusQueue())
                .to(leaveExchange())
                .with(LEAVE_STATUS_ROUTING_KEY);
    }

    @Bean
    public Binding newEmployeeDLQBinding() {
        return BindingBuilder
                .bind(newEmployeeDLQ())
                .to(deadLetterExchange())
                .with("employee.new.dlq");
    }

    @Bean
    public Binding leaveStatusDLQBinding() {
        return BindingBuilder
                .bind(leaveStatusDLQ())
                .to(deadLetterExchange())
                .with("leave.status.dlq");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setDefaultRequeueRejected(false);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        return factory;
    }
}

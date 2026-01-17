package com.abhishek.ems.service;

import com.abhishek.ems.config.RabbitMQConfig;
import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.dto.event.NewEmployeeEvent;
import com.abhishek.ems.enums.LeaveStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationProducerTest {

        @Mock
        private AmqpTemplate amqpTemplate;

        @InjectMocks
        private NotificationProducer notificationProducer;

        @Test
        void publishNewEmployeeEvent_WhenSuccessful_ShouldLogInfo() {
                NewEmployeeEvent event = new NewEmployeeEvent(1L, "John", "john@test.com", "IT", null, null,
                                LocalDateTime.now());

                notificationProducer.publishNewEmployeeEvent(event);

                verify(amqpTemplate).convertAndSend(
                                eq(RabbitMQConfig.EMPLOYEE_EXCHANGE),
                                eq(RabbitMQConfig.NEW_EMPLOYEE_ROUTING_KEY),
                                eq(event));
        }

        @Test
        void publishNewEmployeeEvent_WhenException_ShouldLogCriticalError() {
                NewEmployeeEvent event = new NewEmployeeEvent(1L, "John", "john@test.com", "IT", null, null,
                                LocalDateTime.now());
                doThrow(new AmqpException("Connection failed")).when(amqpTemplate).convertAndSend(anyString(),
                                anyString(),
                                any(Object.class));

                notificationProducer.publishNewEmployeeEvent(event);

                verify(amqpTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
        }

        @Test
        void publishLeaveStatusChangeEvent_WhenSuccessful_ShouldLogInfo() {
                LeaveStatusChangeEvent event = new LeaveStatusChangeEvent(
                                1L, 1L, "John", "john@test.com", LocalDate.now(), LocalDate.now(), LeaveStatus.APPROVED,
                                "Admin", null, null,
                                LocalDateTime.now());

                notificationProducer.publishLeaveStatusChangeEvent(event);

                verify(amqpTemplate).convertAndSend(
                                eq(RabbitMQConfig.LEAVE_EXCHANGE),
                                eq(RabbitMQConfig.LEAVE_STATUS_ROUTING_KEY),
                                eq(event));
        }

        @Test
        void publishLeaveStatusChangeEvent_WhenException_ShouldLogCriticalError() {
                LeaveStatusChangeEvent event = new LeaveStatusChangeEvent(
                                1L, 1L, "John", "john@test.com", LocalDate.now(), LocalDate.now(), LeaveStatus.APPROVED,
                                "Admin", null, null,
                                LocalDateTime.now());
                doThrow(new AmqpException("Connection failed")).when(amqpTemplate).convertAndSend(anyString(),
                                anyString(),
                                any(Object.class));

                notificationProducer.publishLeaveStatusChangeEvent(event);

                verify(amqpTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
        }
}

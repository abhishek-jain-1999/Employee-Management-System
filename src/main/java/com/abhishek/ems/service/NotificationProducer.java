package com.abhishek.ems.service;

import com.abhishek.ems.config.RabbitMQConfig;
import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.dto.event.NewEmployeeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

        private final AmqpTemplate amqpTemplate;

        public void publishNewEmployeeEvent(NewEmployeeEvent event) {
                try {
                        log.info("Publishing new employee event for: {} (ID: {})",
                                        event.getFullName(), event.getEmployeeId());

                        amqpTemplate.convertAndSend(
                                        RabbitMQConfig.EMPLOYEE_EXCHANGE,
                                        RabbitMQConfig.NEW_EMPLOYEE_ROUTING_KEY,
                                        event);

                        log.info("Successfully published new employee event for employee ID: {}",
                                        event.getEmployeeId());

                } catch (AmqpException e) {
                        log.error("Failed to publish new employee event for employee ID: {}. Error: {}",
                                        event.getEmployeeId(), e.getMessage(), e);
                }
        }

        public void publishLeaveStatusChangeEvent(LeaveStatusChangeEvent event) {
                try {
                        log.info("Publishing leave status change event for leave ID: {} - Status: {}",
                                        event.getLeaveRequestId(), event.getNewStatus());

                        amqpTemplate.convertAndSend(
                                        RabbitMQConfig.LEAVE_EXCHANGE,
                                        RabbitMQConfig.LEAVE_STATUS_ROUTING_KEY,
                                        event);

                        log.info("Successfully published leave status change event for leave ID: {}",
                                        event.getLeaveRequestId());

                } catch (AmqpException e) {
                        log.error("Failed to publish leave status change event for leave ID: {}. Error: {}",
                                        event.getLeaveRequestId(), e.getMessage(), e);
                }
        }
}

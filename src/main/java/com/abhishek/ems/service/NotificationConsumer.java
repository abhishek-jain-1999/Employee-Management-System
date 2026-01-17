package com.abhishek.ems.service;

import com.abhishek.ems.config.RabbitMQConfig;
import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.dto.event.NewEmployeeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.NEW_EMPLOYEE_QUEUE)
    public void handleNewEmployeeEvent(NewEmployeeEvent event) {
        try {
            log.info("Received new employee event for: {} (ID: {})",
                    event.getFullName(), event.getEmployeeId());

            notificationService.sendNotification(
                    event.getEmail(),
                    event.getSubject(),
                    event.getContent());

            log.info("Successfully processed new employee notification for employee ID: {}",
                    event.getEmployeeId());

        } catch (Exception e) {
            log.error("Failed to process new employee event for employee ID: {}. Error: {}",
                    event.getEmployeeId(), e.getMessage(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.LEAVE_STATUS_QUEUE)
    public void handleLeaveStatusChangeEvent(LeaveStatusChangeEvent event) {
        try {
            log.info("Received leave status change event - Leave ID: {}, New Status: {}",
                    event.getLeaveRequestId(), event.getNewStatus());

            notificationService.sendNotification(
                    event.getEmployeeEmail(),
                    event.getSubject(),
                    event.getContent());

            log.info("Successfully processed leave status notification for leave ID: {}",
                    event.getLeaveRequestId());

        } catch (Exception e) {
            log.error("Failed to process leave status change event for leave ID: {}. Error: {}",
                    event.getLeaveRequestId(), e.getMessage(), e);
            throw e;
        }
    }
}

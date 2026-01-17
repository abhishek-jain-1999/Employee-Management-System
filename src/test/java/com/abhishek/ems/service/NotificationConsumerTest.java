package com.abhishek.ems.service;

import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.dto.event.NewEmployeeEvent;
import com.abhishek.ems.enums.LeaveStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationConsumer notificationConsumer;

    private NewEmployeeEvent newEmployeeEvent;
    private LeaveStatusChangeEvent leaveStatusChangeEvent;

    @BeforeEach
    void setUp() {
        newEmployeeEvent = new NewEmployeeEvent(
                1L, "John Doe", "john@example.com", "Engineering",
                "Welcome", "Welcome Content",
                LocalDateTime.now());

        leaveStatusChangeEvent = new LeaveStatusChangeEvent(
                1L, 1L, "John Doe", "john@example.com",
                LocalDate.now(), LocalDate.now().plusDays(2),
                LeaveStatus.APPROVED, "Admin", "Update", "Update Content", LocalDateTime.now());
    }

    @Test
    void handleNewEmployeeEvent_ShouldCallNotificationService() {
        notificationConsumer.handleNewEmployeeEvent(newEmployeeEvent);

        verify(notificationService).sendNotification(
                eq(newEmployeeEvent.getEmail()),
                eq(newEmployeeEvent.getSubject()),
                eq(newEmployeeEvent.getContent()));
    }

    @Test
    void handleLeaveStatusChangeEvent_ShouldCallNotificationService() {
        notificationConsumer.handleLeaveStatusChangeEvent(leaveStatusChangeEvent);

        verify(notificationService).sendNotification(
                eq(leaveStatusChangeEvent.getEmployeeEmail()),
                eq(leaveStatusChangeEvent.getSubject()),
                eq(leaveStatusChangeEvent.getContent()));
    }

    @Test
    void handleNewEmployeeEvent_WhenException_ShouldThrow() {
        assertThrows(Exception.class, () -> notificationConsumer.handleNewEmployeeEvent(null));
    }

    @Test
    void handleLeaveStatusChangeEvent_WhenException_ShouldThrow() {
        assertThrows(Exception.class, () -> notificationConsumer.handleLeaveStatusChangeEvent(null));
    }
}

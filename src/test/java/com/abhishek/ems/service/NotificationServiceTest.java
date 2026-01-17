package com.abhishek.ems.service;

import com.abhishek.ems.notification.NotificationChannel;
import com.abhishek.ems.notification.NotificationChannelFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationChannelFactory channelFactory;

    @Mock
    private NotificationChannel emailChannel;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void sendNotification_WithMultipleChannels_ShouldSendToAll() {
        when(channelFactory.getEnabledChannels()).thenReturn(List.of(emailChannel));
        when(emailChannel.supports(anyString())).thenReturn(true);
        when(emailChannel.send(anyString(), anyString(), anyString())).thenReturn(true);

        notificationService.sendNotification("test@example.com", "Subject", "Content");

        verify(emailChannel, times(1)).send("test@example.com", "Subject", "Content");
    }

    @Test
    void sendNotification_WhenNoChannelsEnabled_ShouldLogWarning() {
        when(channelFactory.getEnabledChannels()).thenReturn(Collections.emptyList());

        notificationService.sendNotification("test@example.com", "Subject", "Content");

        verify(emailChannel, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void sendNotification_SpecificChannel_ShouldSendOnlyToThatChannel() {
        when(channelFactory.getChannel("EMAIL")).thenReturn(emailChannel);
        when(emailChannel.isEnabled()).thenReturn(true);
        when(emailChannel.supports(anyString())).thenReturn(true);
        when(emailChannel.send(anyString(), anyString(), anyString())).thenReturn(true);

        notificationService.sendNotification("test@example.com", "Subject", "Content", "EMAIL");

        verify(emailChannel, times(1)).send("test@example.com", "Subject", "Content");
    }

    @Test
    void sendNotification_WhenSomeChannelsFail_ShouldContinueWithOthers() {
        NotificationChannel smsChannel = mock(NotificationChannel.class);

        when(channelFactory.getEnabledChannels()).thenReturn(Arrays.asList(emailChannel, smsChannel));
        when(emailChannel.supports(anyString())).thenReturn(true);
        when(emailChannel.send(anyString(), anyString(), anyString())).thenReturn(true);
        when(emailChannel.getChannelType()).thenReturn("EMAIL");

        when(smsChannel.supports(anyString())).thenReturn(true);
        when(smsChannel.send(anyString(), anyString(), anyString())).thenReturn(false);
        when(smsChannel.getChannelType()).thenReturn("SMS");

        notificationService.sendNotification("test@example.com", "Subject", "Content");

        verify(emailChannel, times(1)).send(anyString(), anyString(), anyString());
        verify(smsChannel, times(1)).send(anyString(), anyString(), anyString());
    }

    @Test
    void sendNotification_SpecificChannel_WhenChannelNotFound_ShouldLogError() {
        when(channelFactory.getChannel("INVALID")).thenReturn(null);

        notificationService.sendNotification("test@example.com", "Subject", "Content", "INVALID");

        verify(emailChannel, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void sendNotification_SpecificChannel_WhenChannelDisabled_ShouldLogWarning() {
        when(channelFactory.getChannel("EMAIL")).thenReturn(emailChannel);
        when(emailChannel.isEnabled()).thenReturn(false);

        notificationService.sendNotification("test@example.com", "Subject", "Content", "EMAIL");

        verify(emailChannel, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void sendNotification_WhenChannelNotEligible_ShouldNotSend() {
        when(channelFactory.getEnabledChannels()).thenReturn(List.of(emailChannel));
        when(emailChannel.supports(anyString())).thenReturn(false);

        notificationService.sendNotification("invalid-recipient", "Subject", "Content");

        verify(emailChannel, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void getChannelStatus_ShouldReturnAllChannelStatuses() {
        NotificationChannel smsChannel = mock(NotificationChannel.class);

        when(channelFactory.getAllChannels()).thenReturn(Arrays.asList(emailChannel, smsChannel));
        when(emailChannel.getChannelType()).thenReturn("EMAIL");
        when(emailChannel.isEnabled()).thenReturn(true);
        when(smsChannel.getChannelType()).thenReturn("SMS");
        when(smsChannel.isEnabled()).thenReturn(false);

        Map<String, Boolean> status = notificationService.getChannelStatus();

        assertEquals(2, status.size());
        assertTrue(status.get("EMAIL"));
        assertFalse(status.get("SMS"));
    }
}

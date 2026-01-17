package com.abhishek.ems.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationChannelFactoryTest {

    @Mock
    private NotificationChannel emailChannel;

    @Mock
    private NotificationChannel smsChannel;

    private NotificationChannelFactory factory;

    @BeforeEach
    void setUp() {
        factory = new NotificationChannelFactory(Arrays.asList(emailChannel, smsChannel));
    }

    @Test
    void getEnabledChannels_ShouldReturnOnlyEnabled() {
        when(emailChannel.isEnabled()).thenReturn(true);
        when(smsChannel.isEnabled()).thenReturn(false);

        List<NotificationChannel> enabled = factory.getEnabledChannels();

        assertEquals(1, enabled.size());
        assertEquals(emailChannel, enabled.getFirst());
    }

    @Test
    void getChannel_WhenExists_ShouldReturnChannel() {
        when(emailChannel.getChannelType()).thenReturn("EMAIL");

        NotificationChannel channel = factory.getChannel("EMAIL");

        assertEquals(emailChannel, channel);
    }

    @Test
    void getChannel_WhenNotExists_ShouldReturnNull() {
        // Need to ensure existing mock calls behave correctly
        when(emailChannel.getChannelType()).thenReturn("EMAIL");
        when(smsChannel.getChannelType()).thenReturn("SMS");

        NotificationChannel channel = factory.getChannel("PUSH");

        assertNull(channel);
    }

    @Test
    void getAllChannels_ShouldReturnAll() {
        assertEquals(2, factory.getAllChannels().size());
    }

    @Test
    void hasEnabledChannels_ShouldReturnTrueIfOneEnabled() {
        when(emailChannel.isEnabled()).thenReturn(true);
        assertTrue(factory.hasEnabledChannels());
    }

    @Test
    void hasEnabledChannels_ShouldReturnFalseIfNoneEnabled() {
        when(emailChannel.isEnabled()).thenReturn(false);
        when(smsChannel.isEnabled()).thenReturn(false);
        assertFalse(factory.hasEnabledChannels());
    }
}

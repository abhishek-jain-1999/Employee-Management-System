package com.abhishek.ems.notification.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith({ MockitoExtension.class, OutputCaptureExtension.class })
class EmailNotificationChannelTest {

    @InjectMocks
    private EmailNotificationChannel emailChannel;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailChannel, "enabled", true);
        ReflectionTestUtils.setField(emailChannel, "fromEmail", "noreply@test.com");
    }

    @Test
    void send_WhenEnabled_ShouldSendAndLog(CapturedOutput output) {
        boolean result = emailChannel.send("test@example.com", "Test Subject", "Test Content");

        assertTrue(result);
        assertTrue(output.getOut().contains("EMAIL SIMULATION"));
        assertTrue(output.getOut().contains("Test Subject"));
    }

    @Test
    void send_WhenDisabled_ShouldReturnFalse(CapturedOutput output) {
        ReflectionTestUtils.setField(emailChannel, "enabled", false);

        boolean result = emailChannel.send("test@example.com", "Test Subject", "Test Content");

        assertFalse(result);
        assertFalse(output.getOut().contains("EMAIL SIMULATION"));
    }

    @Test
    void send_WhenLongContent_ShouldTruncate(CapturedOutput output) {
        String longContent = "A".repeat(100);
        emailChannel.send("test@example.com", "Subject", longContent);

        assertTrue(output.getOut().contains("A..."));
    }

    @Test
    void getChannelType_ShouldReturnEmail() {
        assertEquals("EMAIL", emailChannel.getChannelType());
    }

    @Test
    void isEnabled_ShouldReturnConfiguredValue() {
        assertTrue(emailChannel.isEnabled());

        ReflectionTestUtils.setField(emailChannel, "enabled", false);
        assertFalse(emailChannel.isEnabled());
    }
}

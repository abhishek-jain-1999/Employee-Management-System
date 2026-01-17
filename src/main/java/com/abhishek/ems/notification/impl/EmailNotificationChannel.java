package com.abhishek.ems.notification.impl;

import com.abhishek.ems.notification.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class EmailNotificationChannel implements NotificationChannel {

    @Value("${notification.email.enabled:true}")
    private boolean enabled;

    @Value("${notification.email.from:noreply@ems.com}")
    private String fromEmail;

    @Override
    public boolean send(String recipient, String subject, String content) {
        if (!enabled) {
            log.debug("Email channel is disabled, skipping email to: {}", recipient);
            return false;
        }

        try {
            log.info("📧 [EMAIL CHANNEL] Preparing to send email");

            simulateEmailSending(recipient, subject, content);

            log.info("✅ [EMAIL CHANNEL] Email sent successfully to: {}", recipient);
            return true;

        } catch (Exception e) {
            log.error("❌ [EMAIL CHANNEL] Failed to send email to: {}. Error: {}",
                    recipient, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String getChannelType() {
        return "EMAIL";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean supports(String recipient) {
        if (recipient == null)
            return false;
        // Simple email validation regex
        return recipient.contains("@") && recipient.contains(".");
    }

    private void simulateEmailSending(String recipient, String subject, String content) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        log.info("╔════════════════════════════════════════════════════════════════╗");
        log.info("║                    EMAIL SIMULATION                            ║");
        log.info("╠════════════════════════════════════════════════════════════════╣");
        log.info("║ Timestamp    : {}                                   ║", timestamp);
        log.info("║ From         : {}                             ║", fromEmail);
        log.info("║ To           : {}                       ║", String.format("%-40s", recipient));
        log.info("║ Subject      : {}                       ║", String.format("%-40s", subject));
        log.info("╠════════════════════════════════════════════════════════════════╣");
        log.info("║ Content:                                                       ║");

        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.length() > 62) {
                log.info("║ {}... ║", String.format("%-59s", line.substring(0, 59)));
            } else {
                log.info("║ {}║", String.format("%-62s", line));
            }
        }

        log.info("╚════════════════════════════════════════════════════════════════╝");

        // Simulate email sending delay
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

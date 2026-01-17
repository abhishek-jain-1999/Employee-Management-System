package com.abhishek.ems.service;

import com.abhishek.ems.notification.NotificationChannel;
import com.abhishek.ems.notification.NotificationChannelFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationChannelFactory channelFactory;

    /**
     * Send notification through all eligible and enabled channels
     */
    @Async
    public void sendNotification(String recipient, String subject, String content) {
        List<NotificationChannel> eligibleChannels = channelFactory.getEnabledChannels().stream()
                .filter(channel -> channel.supports(recipient))
                .collect(Collectors.toList());

        if (eligibleChannels.isEmpty()) {
            log.warn("No eligible notification channels found for recipient: {}", recipient);
            return;
        }

        log.info("Sending notification to {} through {} eligible channel(s)", recipient, eligibleChannels.size());

        Map<String, Boolean> results = new HashMap<>();

        for (NotificationChannel channel : eligibleChannels) {
            boolean success = channel.send(recipient, subject, content);
            results.put(channel.getChannelType(), success);
        }

        long successCount = results.values().stream().filter(Boolean::booleanValue).count();
        log.info("Notification delivery summary - Sent: {}/{} channels", successCount, eligibleChannels.size());
    }

    /**
     * Send notification through specific channel
     */
    @Async
    public void sendNotification(String recipient, String subject, String content, String channelType) {
        NotificationChannel channel = channelFactory.getChannel(channelType);

        if (channel == null) {
            log.error("Notification channel not found: {}", channelType);
            return;
        }

        if (!channel.isEnabled()) {
            log.warn("Notification channel {} is disabled", channelType);
            return;
        }

        if (!channel.supports(recipient)) {
            log.warn("Notification channel {} does not support recipient: {}", channelType, recipient);
            return;
        }

        log.info("Sending notification to {} via {} channel", recipient, channelType);
        boolean success = channel.send(recipient, subject, content);

        if (success) {
            log.info("Notification sent successfully via {}", channelType);
        } else {
            log.error("Failed to send notification via {}", channelType);
        }
    }

    /**
     * Get status of all notification channels
     */
    public Map<String, Boolean> getChannelStatus() {
        Map<String, Boolean> status = new HashMap<>();

        for (NotificationChannel channel : channelFactory.getAllChannels()) {
            status.put(channel.getChannelType(), channel.isEnabled());
        }

        return status;
    }
}

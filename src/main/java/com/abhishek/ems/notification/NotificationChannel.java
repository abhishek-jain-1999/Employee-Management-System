package com.abhishek.ems.notification;

public interface NotificationChannel {

    /**
     * Send notification through this channel
     * 
     * @param recipient The recipient identifier (email, phone, etc.)
     * @param subject   The notification subject
     * @param content   The notification content
     * @return true if sent successfully, false otherwise
     */
    boolean send(String recipient, String subject, String content);

    /**
     * Get the channel type identifier
     * 
     * @return Channel type name
     */
    String getChannelType();

    /**
     * Check if this channel is enabled
     * 
     * @return true if enabled, false otherwise
     */
    boolean isEnabled();

    /**
     * Check if this channel supports the given recipient format
     * 
     * @param recipient The recipient identifier
     * @return true if supported, false otherwise
     */
    boolean supports(String recipient);
}

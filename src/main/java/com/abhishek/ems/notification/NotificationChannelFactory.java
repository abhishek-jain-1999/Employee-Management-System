package com.abhishek.ems.notification;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Component
@Slf4j
public class NotificationChannelFactory {
    
    private final List<NotificationChannel> allChannels;


    @Autowired
    public NotificationChannelFactory(List<NotificationChannel> allChannels) {
        this.allChannels = allChannels != null ? allChannels : Collections.emptyList();
    }

    @PostConstruct
    public void init() {
        log.info("Initialized NotificationChannelFactory with {} channel(s): {}",
                allChannels.size(),
                allChannels.stream().map(NotificationChannel::getChannelType).collect(Collectors.toList()));
    }

    public List<NotificationChannel> getEnabledChannels() {
        List<NotificationChannel> enabled = allChannels.stream()
                .filter(NotificationChannel::isEnabled)
                .collect(Collectors.toList());

        log.debug("Found {} enabled notification channels", enabled.size());
        return enabled;
    }


    public NotificationChannel getChannel(String channelType) {
        return allChannels.stream()
                .filter(channel -> channel.getChannelType().equalsIgnoreCase(channelType))
                .findFirst()
                .orElse(null);
    }
    

    public boolean hasEnabledChannels() {
        return allChannels.stream().anyMatch(NotificationChannel::isEnabled);
    }
}

package com.sems.strategy;

import com.sems.entity.NotificationLog;
import com.sems.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationService.class);
    private final NotificationLogRepository logRepository;

    public SmsNotificationService(NotificationLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Override
    public String getChannel() {
        return "SMS";
    }

    @Override
    public void send(String recipient, String subject, String message) {
        log.info("[SMS -> {}] {}: {}", recipient, subject, message);
        logRepository.save(new NotificationLog("SMS", recipient, subject, message));
    }
}

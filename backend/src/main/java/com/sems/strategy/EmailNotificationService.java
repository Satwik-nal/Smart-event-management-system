package com.sems.strategy;

import com.sems.entity.NotificationLog;
import com.sems.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final NotificationLogRepository logRepository;
    private final JavaMailSender mailSender;
    private final String mailHost;

    public EmailNotificationService(
            NotificationLogRepository logRepository,
            @Autowired(required = false) JavaMailSender mailSender,
            @Value("${spring.mail.host:}") String mailHost) {
        this.logRepository = logRepository;
        this.mailSender = mailSender;
        this.mailHost = mailHost;
    }

    @Override
    public String getChannel() {
        return "EMAIL";
    }

    @Override
    public void send(String recipient, String subject, String message) {
        log.info("[EMAIL -> {}] {} | {}", recipient, subject, message);
        logRepository.save(new NotificationLog("EMAIL", recipient, subject, message));

        // Send actual SMTP mail only when spring.mail.host is configured
        if (mailSender != null && mailHost != null && !mailHost.isBlank()) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(recipient);
                mail.setSubject(subject);
                mail.setText(message);
                mailSender.send(mail);
            } catch (Exception ex) {
                log.warn("SMTP delivery skipped/failed for {}: {}", recipient, ex.getMessage());
            }
        }
    }
}

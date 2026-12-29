package com.exam.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Kafka consumer for "exam-submitted" events
@Component
public class ExamSubmittedListener {

    private static final Logger log = LoggerFactory.getLogger(ExamSubmittedListener.class);
    private final NotificationManagementService service;

    public ExamSubmittedListener(NotificationManagementService service) {
        this.service = service;
    }

    @KafkaListener(topics = "exam-submitted", groupId = "notification-service-group")
    public void onExamSubmitted(String message) {
        log.info("NotificationService received exam-submitted event: {}", message);
        service.createFromExamSubmittedEvent(message);
    }
}

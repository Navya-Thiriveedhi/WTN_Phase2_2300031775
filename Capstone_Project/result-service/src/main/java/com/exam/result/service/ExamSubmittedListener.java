package com.exam.result.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Kafka consumer for "exam-submitted" events
@Component
public class ExamSubmittedListener {

    private static final Logger log = LoggerFactory.getLogger(ExamSubmittedListener.class);
    private final ResultManagementService resultService;

    public ExamSubmittedListener(ResultManagementService resultService) {
        this.resultService = resultService;
    }

    @KafkaListener(topics = "exam-submitted", groupId = "result-service-group")
    public void onExamSubmitted(String message) {
        log.info("ResultService received exam-submitted event: {}", message);
        resultService.saveFromEventJson(message);
    }
}

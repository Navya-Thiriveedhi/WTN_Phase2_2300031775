package com.exam.notification.service;

import com.exam.notification.model.Notification;
import com.exam.notification.repository.NotificationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationManagementService {

    private static final Logger log = LoggerFactory.getLogger(NotificationManagementService.class);

    private final NotificationRepository repo;
    private final ObjectMapper objectMapper;

    public NotificationManagementService(NotificationRepository repo, ObjectMapper objectMapper) {
        this.repo = repo;
        this.objectMapper = objectMapper;
    }

    public void createFromExamSubmittedEvent(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            String examTitle = node.get("examTitle").asText();
            String studentEmail = node.get("studentEmail").asText();
            String studentName = node.get("studentName").asText();
            int totalScore = node.get("totalScore").asInt();
            int maxMarks = node.get("maxMarks").asInt();
            String status = node.get("status").asText();

            String studentMsg = "SUBMITTED".equalsIgnoreCase(status)
                    ? "Your exam '" + examTitle + "' was submitted. MCQ score: " + totalScore + "/" + maxMarks + ". Programming answers await faculty grading."
                    : "Your exam '" + examTitle + "' is graded. Final score: " + totalScore + "/" + maxMarks + ".";

            repo.save(new Notification(studentEmail, "STUDENT", "Exam Result Update", studentMsg));
            repo.save(new Notification("faculty@exam.com", "FACULTY", "Exam Submission",
                    studentName + " (" + studentEmail + ") submitted '" + examTitle + "' — status: " + status + ", score: " + totalScore + "/" + maxMarks + "."));

            log.info("Notification saved for {} on exam '{}'", studentEmail, examTitle);
        } catch (Exception e) {
            log.error("Failed to create notification from event: {}", e.getMessage());
        }
    }

    public List<Notification> getMyNotifications(String email, String role) {
        return repo.findByRecipientEmailOrRecipientRoleOrderByCreatedAtDesc(email, role);
    }

    public List<Notification> getAllNotifications() {
        return repo.findAllByOrderByCreatedAtDesc();
    }
}

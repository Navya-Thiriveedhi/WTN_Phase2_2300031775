package com.exam.notification.service;

import com.exam.notification.model.Notification;
import com.exam.notification.repository.NotificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationManagementServiceTest {

    @Mock
    private NotificationRepository repo;

    @InjectMocks
    private NotificationManagementService service;

    @Test
    void createsStudentAndFacultyNotifications() {
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        String json = """
                {
                  "examTitle": "60 MCQ Exam",
                  "studentEmail": "student@exam.com",
                  "studentName": "Demo Student",
                  "totalScore": 50,
                  "maxMarks": 60,
                  "status": "GRADED"
                }
                """;

        service.createFromExamSubmittedEvent(json);
        verify(repo, times(2)).save(any(Notification.class));
    }
}

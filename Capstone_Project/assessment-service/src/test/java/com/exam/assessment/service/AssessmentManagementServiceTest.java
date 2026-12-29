package com.exam.assessment.service;

import com.exam.assessment.dto.AnswerInput;
import com.exam.assessment.model.ExamAttempt;
import com.exam.assessment.repository.ExamAttemptRepository;
import com.exam.assessment.repository.StudentAnswerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssessmentManagementServiceTest {

    @Mock
    private ExamAttemptRepository attemptRepo;

    @Mock
    private StudentAnswerRepository answerRepo;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private AssessmentManagementService service;

    @Test
    void secondAttemptIsBlocked() {
        ExamAttempt existing = new ExamAttempt();
        existing.setId(1L);
        when(attemptRepo.findByExamIdAndStudentId(10L, 3L)).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class,
                () -> service.startAttempt(10L, 3L, "student@exam.com", "Demo Student", "Bearer x"));
    }

    @Test
    void submitEvaluatesMcqAndPublishesKafkaEvent() {
        ReflectionTestUtils.setField(service, "examServiceUrl", "http://localhost:8083");
        ReflectionTestUtils.setField(service, "questionServiceUrl", "http://localhost:8082");
        ReflectionTestUtils.setField(service, "internalApiKey", "key");
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());

        ExamAttempt attempt = new ExamAttempt();
        attempt.setId(5L);
        attempt.setExamId(10L);
        attempt.setExamTitle("Java Quiz");
        attempt.setStudentId(3L);
        attempt.setStudentEmail("student@exam.com");
        attempt.setStudentName("Demo Student");
        attempt.setStatus("IN_PROGRESS");

        when(attemptRepo.findById(5L)).thenReturn(Optional.of(attempt));
        when(attemptRepo.save(any(ExamAttempt.class))).thenAnswer(inv -> inv.getArgument(0));
        when(restTemplate.exchange(eq("http://localhost:8083/api/exams/10"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("title", "Java Quiz", "questionIds", List.of(1, 2))));
        when(restTemplate.exchange(eq("http://localhost:8082/api/questions/internal/by-ids"), eq(HttpMethod.POST), any(HttpEntity.class), eq(List.class)))
                .thenReturn(ResponseEntity.ok(List.of(
                        Map.of("id", 1, "questionType", "MCQ", "correctOption", "B", "marks", 1),
                        Map.of("id", 2, "questionType", "MCQ", "correctOption", "A", "marks", 1)
                )));

        AnswerInput a1 = new AnswerInput();
        a1.setQuestionId(1L);
        a1.setSelectedOption("B"); // correct

        AnswerInput a2 = new AnswerInput();
        a2.setQuestionId(2L);
        a2.setSelectedOption("C"); // wrong

        ExamAttempt result = service.submitAttempt(5L, 3L, List.of(a1, a2), "Bearer x");

        assertEquals(1, result.getMcqScore());
        assertEquals(2, result.getMaxMarks());
        assertEquals("GRADED", result.getStatus());
        verify(kafkaTemplate).send(eq("exam-submitted"), eq("5"), anyString());
    }
}

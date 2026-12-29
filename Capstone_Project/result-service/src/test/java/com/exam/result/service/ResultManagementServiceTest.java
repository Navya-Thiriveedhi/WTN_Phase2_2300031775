package com.exam.result.service;

import com.exam.result.model.Result;
import com.exam.result.repository.ResultRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResultManagementServiceTest {

    @Mock
    private ResultRepository repo;

    @InjectMocks
    private ResultManagementService service;

    @Test
    void processesExamSubmittedKafkaEvent() {
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        when(repo.findByAttemptId(1L)).thenReturn(Optional.empty());
        when(repo.save(any(Result.class))).thenAnswer(inv -> inv.getArgument(0));

        String json = """
                {
                  "attemptId": 1,
                  "examId": 2,
                  "examTitle": "60 MCQ Exam",
                  "studentId": 3,
                  "studentEmail": "student@exam.com",
                  "studentName": "Demo Student",
                  "mcqScore": 48,
                  "programmingScore": 0,
                  "totalScore": 48,
                  "maxMarks": 60,
                  "status": "GRADED"
                }
                """;

        Result saved = service.saveFromEventJson(json);
        assertEquals(80.0, saved.getPercentage());
        assertEquals("A", saved.getGrade());
        assertEquals("PUBLISHED", saved.getStatus());
    }

    @Test
    void calculatesAnalyticsSummary() {
        Result r1 = new Result();
        r1.setExamTitle("Quiz 1");
        r1.setPercentage(60.0);
        r1.setTotalScore(6);
        r1.setMaxMarks(10);

        Result r2 = new Result();
        r2.setExamTitle("Quiz 2");
        r2.setPercentage(90.0);
        r2.setTotalScore(9);
        r2.setMaxMarks(10);

        Map<String, Object> stats = service.getAnalytics(List.of(r1, r2));
        assertEquals(2, stats.get("totalExams"));
        assertEquals(75.0, stats.get("averagePercentage"));
        assertEquals(90.0, stats.get("highestPercentage"));
    }
}

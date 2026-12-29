package com.exam.exam.service;

import com.exam.exam.dto.ExamRequest;
import com.exam.exam.dto.ExamResponse;
import com.exam.exam.model.Exam;
import com.exam.exam.repository.ExamQuestionRepository;
import com.exam.exam.repository.ExamRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamManagementServiceTest {

    @Mock
    private ExamRepository examRepository;

    @Mock
    private ExamQuestionRepository examQuestionRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExamManagementService service;

    @Test
    void createExamWithQuestionsSuccess() {
        ExamRequest req = new ExamRequest();
        req.setTitle("Midterm 60 MCQ");
        req.setStartTime(LocalDateTime.now());
        req.setEndTime(LocalDateTime.now().plusHours(2));
        req.setDurationMinutes(60);
        req.setQuestionIds(List.of(1L, 2L, 3L));

        when(examRepository.save(any(Exam.class))).thenAnswer(inv -> {
            Exam e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        ExamResponse res = service.createExam(req, "faculty@exam.com");
        assertEquals(10L, res.getId());
        assertEquals(60, res.getDurationMinutes());
        assertEquals(3, res.getTotalMarks());
        verify(examQuestionRepository, times(3)).save(any());
    }

    @Test
    void createExamWithoutQuestionsThrowsError() {
        ExamRequest req = new ExamRequest();
        req.setTitle("Empty Exam");
        req.setStartTime(LocalDateTime.now());
        req.setEndTime(LocalDateTime.now().plusHours(1));
        req.setDurationMinutes(30);
        req.setQuestionIds(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.createExam(req, "faculty@exam.com"));
    }
}

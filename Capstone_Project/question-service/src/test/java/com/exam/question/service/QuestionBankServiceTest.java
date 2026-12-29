package com.exam.question.service;

import com.exam.question.dto.StudentQuestionDto;
import com.exam.question.model.Question;
import com.exam.question.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionBankServiceTest {

    @Mock
    private QuestionRepository repo;

    @InjectMocks
    private QuestionBankService service;

    @Test
    void studentDtoHidesCorrectAnswer() {
        Question q = new Question("2+2?", "Math", "MCQ", "3", "4", "5", "6", "B", 1, "faculty@exam.com");
        q.setId(1L);
        when(repo.findAllById(List.of(1L))).thenReturn(List.of(q));

        List<StudentQuestionDto> result = service.getStudentQuestionsByIds(List.of(1L));
        assertEquals(1, result.size());
        assertEquals("2+2?", result.get(0).getQuestionText());
        // StudentQuestionDto has no correctOption field by design
        assertEquals(1, result.get(0).getMarks());
    }

    @Test
    void createProgrammingQuestionClearsOptions() {
        Question q = new Question("Reverse a string", "Java", "PROGRAMMING", "a", "b", "c", "d", "A", 10, null);
        when(repo.save(any(Question.class))).thenAnswer(inv -> inv.getArgument(0));

        Question saved = service.createQuestion(q, "faculty@exam.com");
        assertEquals("PROGRAMMING", saved.getQuestionType());
        assertNull(saved.getCorrectOption());
        assertNull(saved.getOptionA());
    }
}

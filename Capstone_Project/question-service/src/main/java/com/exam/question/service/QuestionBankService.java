package com.exam.question.service;

import com.exam.question.dto.StudentQuestionDto;
import com.exam.question.model.Question;
import com.exam.question.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionBankService {

    private final QuestionRepository questionRepository;

    public QuestionBankService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public Question getById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + id));
    }

    public List<Long> getMcqIds(int limit) {
        return questionRepository.findByQuestionType("MCQ").stream()
                .map(Question::getId)
                .limit(limit)
                .toList();
    }

    // Safe list for student exam screen (strips correctOption)
    public List<StudentQuestionDto> getStudentQuestionsByIds(List<Long> ids) {
        return questionRepository.findAllById(ids).stream()
                .map(StudentQuestionDto::fromEntity)
                .toList();
    }

    // Internal use ONLY by AssessmentService for server-side grading
    public List<Question> getQuestionsWithAnswersByIds(List<Long> ids) {
        return questionRepository.findAllById(ids);
    }

    public Question createQuestion(Question q, String createdBy) {
        normalizeQuestion(q);
        q.setId(null);
        q.setCreatedBy(createdBy);
        return questionRepository.save(q);
    }

    public Question updateQuestion(Long id, Question updated) {
        Question existing = getById(id);
        normalizeQuestion(updated);
        existing.setQuestionText(updated.getQuestionText());
        existing.setSubject(updated.getSubject());
        existing.setQuestionType(updated.getQuestionType());
        existing.setOptionA(updated.getOptionA());
        existing.setOptionB(updated.getOptionB());
        existing.setOptionC(updated.getOptionC());
        existing.setOptionD(updated.getOptionD());
        existing.setCorrectOption(updated.getCorrectOption());
        existing.setMarks(updated.getMarks());
        return questionRepository.save(existing);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    private void normalizeQuestion(Question q) {
        String type = q.getQuestionType() == null ? "MCQ" : q.getQuestionType().toUpperCase();
        q.setQuestionType(type);
        if (q.getMarks() == null || q.getMarks() < 1) {
            q.setMarks(type.equals("PROGRAMMING") ? 10 : 1);
        }
        if (type.equals("PROGRAMMING")) {
            q.setOptionA(null);
            q.setOptionB(null);
            q.setOptionC(null);
            q.setOptionD(null);
            q.setCorrectOption(null);
        } else if (q.getCorrectOption() != null) {
            q.setCorrectOption(q.getCorrectOption().trim().toUpperCase());
        }
    }
}

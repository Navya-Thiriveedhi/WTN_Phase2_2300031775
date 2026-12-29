package com.exam.question.repository;

import com.exam.question.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuestionType(String questionType);
    List<Question> findBySubjectIgnoreCase(String subject);
}

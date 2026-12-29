package com.exam.exam.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exam_questions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"exam_id", "question_id"})
})
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    public ExamQuestion() {}

    public ExamQuestion(Long examId, Long questionId) {
        this.examId = examId;
        this.questionId = questionId;
    }

    public Long getId() { return id; }
    public Long getExamId() { return examId; }
    public Long getQuestionId() { return questionId; }
}

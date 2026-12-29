package com.exam.assessment.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student_answers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"attempt_id", "question_id"})
})
public class StudentAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "question_type", nullable = false, length = 20)
    private String questionType;

    @Column(name = "selected_option", length = 10)
    private String selectedOption;

    @Column(name = "code_answer", columnDefinition = "TEXT")
    private String codeAnswer;

    @Column(name = "marks_awarded", nullable = false)
    private Integer marksAwarded = 0;

    @Column(name = "max_marks", nullable = false)
    private Integer maxMarks = 1;

    @Column(nullable = false)
    private Boolean evaluated = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getSelectedOption() { return selectedOption; }
    public void setSelectedOption(String selectedOption) { this.selectedOption = selectedOption; }

    public String getCodeAnswer() { return codeAnswer; }
    public void setCodeAnswer(String codeAnswer) { this.codeAnswer = codeAnswer; }

    public Integer getMarksAwarded() { return marksAwarded; }
    public void setMarksAwarded(Integer marksAwarded) { this.marksAwarded = marksAwarded; }

    public Integer getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Integer maxMarks) { this.maxMarks = maxMarks; }

    public Boolean getEvaluated() { return evaluated; }
    public void setEvaluated(Boolean evaluated) { this.evaluated = evaluated; }
}

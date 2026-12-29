package com.exam.assessment.dto;

public class ProgrammingGradeInput {
    private Long questionId;
    private Integer marksAwarded;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Integer getMarksAwarded() { return marksAwarded; }
    public void setMarksAwarded(Integer marksAwarded) { this.marksAwarded = marksAwarded; }
}

package com.exam.assessment.dto;

public class AnswerInput {
    private Long questionId;
    private String selectedOption; // For MCQ
    private String codeAnswer;     // For PROGRAMMING (never executed)

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getSelectedOption() { return selectedOption; }
    public void setSelectedOption(String selectedOption) { this.selectedOption = selectedOption; }

    public String getCodeAnswer() { return codeAnswer; }
    public void setCodeAnswer(String codeAnswer) { this.codeAnswer = codeAnswer; }
}

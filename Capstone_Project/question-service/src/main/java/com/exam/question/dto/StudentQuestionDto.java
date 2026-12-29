package com.exam.question.dto;

import com.exam.question.model.Question;

// Safe question DTO for students: does NOT contain correctOption
public class StudentQuestionDto {
    private Long id;
    private String questionText;
    private String subject;
    private String questionType;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private Integer marks;

    public static StudentQuestionDto fromEntity(Question q) {
        StudentQuestionDto dto = new StudentQuestionDto();
        dto.id = q.getId();
        dto.questionText = q.getQuestionText();
        dto.subject = q.getSubject();
        dto.questionType = q.getQuestionType();
        dto.optionA = q.getOptionA();
        dto.optionB = q.getOptionB();
        dto.optionC = q.getOptionC();
        dto.optionD = q.getOptionD();
        dto.marks = q.getMarks();
        return dto;
    }

    public Long getId() { return id; }
    public String getQuestionText() { return questionText; }
    public String getSubject() { return subject; }
    public String getQuestionType() { return questionType; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public Integer getMarks() { return marks; }
}

package com.exam.exam.dto;

import com.exam.exam.model.Exam;
import java.time.LocalDateTime;
import java.util.List;

public class ExamResponse {
    private Long id;
    private String title;
    private String description;
    private String subject;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private Integer totalMarks;
    private String createdBy;
    private List<Long> questionIds;

    public static ExamResponse from(Exam exam, List<Long> questionIds) {
        ExamResponse r = new ExamResponse();
        r.id = exam.getId();
        r.title = exam.getTitle();
        r.description = exam.getDescription();
        r.subject = exam.getSubject();
        r.startTime = exam.getStartTime();
        r.endTime = exam.getEndTime();
        r.durationMinutes = exam.getDurationMinutes();
        r.totalMarks = exam.getTotalMarks();
        r.createdBy = exam.getCreatedBy();
        r.questionIds = questionIds;
        return r;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSubject() { return subject; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public Integer getTotalMarks() { return totalMarks; }
    public String getCreatedBy() { return createdBy; }
    public List<Long> getQuestionIds() { return questionIds; }
}

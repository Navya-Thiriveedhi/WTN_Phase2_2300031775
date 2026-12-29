package com.exam.assessment.dto;

// Event payload published to Kafka topic "exam-submitted"
public class ExamSubmittedEvent {
    private Long attemptId;
    private Long examId;
    private String examTitle;
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private Integer mcqScore;
    private Integer programmingScore;
    private Integer totalScore;
    private Integer maxMarks;
    private Boolean hasProgrammingQuestions;
    private String status;
    private String submittedAt;

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Integer getMcqScore() { return mcqScore; }
    public void setMcqScore(Integer mcqScore) { this.mcqScore = mcqScore; }

    public Integer getProgrammingScore() { return programmingScore; }
    public void setProgrammingScore(Integer programmingScore) { this.programmingScore = programmingScore; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public Integer getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Integer maxMarks) { this.maxMarks = maxMarks; }

    public Boolean getHasProgrammingQuestions() { return hasProgrammingQuestions; }
    public void setHasProgrammingQuestions(Boolean hasProgrammingQuestions) { this.hasProgrammingQuestions = hasProgrammingQuestions; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
}

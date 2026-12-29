package com.exam.assessment.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_attempts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_one_attempt_per_student", columnNames = {"exam_id", "student_id"})
})
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "exam_title", nullable = false, length = 200)
    private String examTitle;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "student_email", nullable = false, length = 120)
    private String studentEmail;

    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    // IN_PROGRESS, SUBMITTED, GRADED
    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "mcq_score", nullable = false)
    private Integer mcqScore = 0;

    @Column(name = "programming_score", nullable = false)
    private Integer programmingScore = 0;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore = 0;

    @Column(name = "max_marks", nullable = false)
    private Integer maxMarks = 0;

    @Column(name = "has_programming_questions", nullable = false)
    private Boolean hasProgrammingQuestions = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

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
}

package com.exam.assessment.controller;

import com.exam.assessment.dto.AnswerInput;
import com.exam.assessment.dto.ProgrammingGradeInput;
import com.exam.assessment.model.ExamAttempt;
import com.exam.assessment.service.AssessmentManagementService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentManagementService service;

    public AssessmentController(AssessmentManagementService service) {
        this.service = service;
    }

    @PostMapping("/start/{examId}")
    public ResponseEntity<?> startAttempt(
            @PathVariable Long examId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            Authentication auth) {
        try {
            Claims claims = (Claims) auth.getCredentials();
            Long studentId = ((Number) claims.get("userId")).longValue();
            String studentName = claims.get("fullName", String.class);
            ExamAttempt attempt = service.startAttempt(examId, studentId, auth.getName(), studentName, authHeader);
            return ResponseEntity.status(HttpStatus.CREATED).body(attempt);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<?> submitAttempt(
            @PathVariable Long attemptId,
            @RequestBody List<AnswerInput> answers,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            Authentication auth) {
        try {
            Claims claims = (Claims) auth.getCredentials();
            Long studentId = ((Number) claims.get("userId")).longValue();
            return ResponseEntity.ok(service.submitAttempt(attemptId, studentId, answers, authHeader));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/my-attempts")
    public List<ExamAttempt> myAttempts(Authentication auth) {
        Claims claims = (Claims) auth.getCredentials();
        Long studentId = ((Number) claims.get("userId")).longValue();
        return service.getMyAttempts(studentId);
    }

    @GetMapping("/pending-programming")
    public List<Map<String, Object>> pendingProgramming() {
        return service.getPendingProgrammingSubmissions();
    }

    @PostMapping("/{attemptId}/grade-programming")
    public ResponseEntity<?> gradeProgramming(
            @PathVariable Long attemptId,
            @RequestBody List<ProgrammingGradeInput> grades) {
        try {
            return ResponseEntity.ok(service.gradeProgramming(attemptId, grades));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}

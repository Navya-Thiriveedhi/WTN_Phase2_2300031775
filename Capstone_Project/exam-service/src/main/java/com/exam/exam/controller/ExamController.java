package com.exam.exam.controller;

import com.exam.exam.dto.ExamRequest;
import com.exam.exam.dto.ExamResponse;
import com.exam.exam.service.ExamManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamManagementService service;

    public ExamController(ExamManagementService service) {
        this.service = service;
    }

    @GetMapping
    public List<ExamResponse> getAll() {
        return service.getAllExams();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getExamById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    // Student-safe question list for an exam (no correctOption)
    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getExamQuestions(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            return ResponseEntity.ok(service.getStudentQuestionsForExam(id, authHeader));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Could not fetch questions: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ExamRequest request, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.createExam(request, auth.getName()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.deleteExam(id);
        return ResponseEntity.ok(Map.of("message", "Exam deleted"));
    }
}

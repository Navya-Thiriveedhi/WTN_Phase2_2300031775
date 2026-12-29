package com.exam.question.controller;

import com.exam.question.dto.StudentQuestionDto;
import com.exam.question.model.Question;
import com.exam.question.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionBankService service;

    @Value("${internal.api-key}")
    private String internalApiKey;

    public QuestionController(QuestionBankService service) {
        this.service = service;
    }

    // Faculty/Admin: view all questions (includes correctOption)
    @GetMapping
    public List<Question> getAll() {
        return service.getAllQuestions();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    // Helper for Faculty to quickly grab 60 MCQ IDs for the case study exam
    @GetMapping("/mcq-ids")
    public List<Long> getMcqIds(@RequestParam(defaultValue = "60") int limit) {
        return service.getMcqIds(limit);
    }

    @GetMapping("/count")
    public Map<String, Integer> getCount() {
        return Map.of("total", service.getAllQuestions().size());
    }

    // Safe student endpoint: returns questions WITHOUT correctOption
    @PostMapping("/by-ids")
    public List<StudentQuestionDto> getStudentQuestions(@RequestBody List<Long> ids) {
        return service.getStudentQuestionsByIds(ids);
    }

    // Server-to-server ONLY endpoint for AssessmentService grading
    @PostMapping("/internal/by-ids")
    public ResponseEntity<?> getInternalQuestions(
            @RequestHeader(value = "X-Internal-Key", required = false) String apiKey,
            @RequestBody List<Long> ids) {
        if (apiKey == null || !apiKey.equals(internalApiKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Forbidden: internal endpoint"));
        }
        return ResponseEntity.ok(service.getQuestionsWithAnswersByIds(ids));
    }

    @PostMapping
    public ResponseEntity<Question> create(@RequestBody Question question, Authentication auth) {
        Question saved = service.createQuestion(question, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Question question) {
        try {
            return ResponseEntity.ok(service.updateQuestion(id, question));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.deleteQuestion(id);
        return ResponseEntity.ok(Map.of("message", "Question deleted"));
    }
}

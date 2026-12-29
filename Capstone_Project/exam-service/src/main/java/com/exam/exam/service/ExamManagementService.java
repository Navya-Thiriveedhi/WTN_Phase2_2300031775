package com.exam.exam.service;

import com.exam.exam.dto.ExamRequest;
import com.exam.exam.dto.ExamResponse;
import com.exam.exam.model.Exam;
import com.exam.exam.model.ExamQuestion;
import com.exam.exam.repository.ExamQuestionRepository;
import com.exam.exam.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ExamManagementService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final RestTemplate restTemplate;

    @Value("${services.question-url}")
    private String questionServiceUrl;

    public ExamManagementService(ExamRepository examRepository,
                                 ExamQuestionRepository examQuestionRepository,
                                 RestTemplate restTemplate) {
        this.examRepository = examRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.restTemplate = restTemplate;
    }

    public List<ExamResponse> getAllExams() {
        return examRepository.findAll().stream()
                .map(e -> ExamResponse.from(e, getQuestionIds(e.getId())))
                .toList();
    }

    public ExamResponse getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + id));
        return ExamResponse.from(exam, getQuestionIds(exam.getId()));
    }

    @Transactional
    public ExamResponse createExam(ExamRequest req, String createdBy) {
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("Exam title is required");
        }
        if (req.getStartTime() == null || req.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and end time are required");
        }
        if (req.getDurationMinutes() == null || req.getDurationMinutes() < 1) {
            throw new IllegalArgumentException("Duration must be at least 1 minute");
        }

        List<Long> qIds = req.getQuestionIds() == null ? List.of() : req.getQuestionIds().stream().distinct().toList();
        if (qIds.isEmpty()) {
            throw new IllegalArgumentException("Select at least one question");
        }

        Exam exam = new Exam();
        exam.setTitle(req.getTitle().trim());
        exam.setDescription(req.getDescription());
        exam.setSubject(req.getSubject());
        exam.setStartTime(req.getStartTime());
        exam.setEndTime(req.getEndTime());
        exam.setDurationMinutes(req.getDurationMinutes());
        exam.setTotalMarks(req.getTotalMarks() != null && req.getTotalMarks() > 0 ? req.getTotalMarks() : qIds.size());
        exam.setCreatedBy(createdBy);
        exam = examRepository.save(exam);

        for (Long qId : qIds) {
            examQuestionRepository.save(new ExamQuestion(exam.getId(), qId));
        }

        return ExamResponse.from(exam, qIds);
    }

    @Transactional
    public void deleteExam(Long id) {
        examQuestionRepository.deleteByExamId(id);
        examRepository.deleteById(id);
    }

    // Calls QuestionService student-safe endpoint (never includes correctOption)
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getStudentQuestionsForExam(Long examId, String authHeader) {
        List<Long> qIds = getQuestionIds(examId);
        if (qIds.isEmpty()) {
            return List.of();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authHeader != null) {
            headers.set("Authorization", authHeader);
        }
        HttpEntity<List<Long>> entity = new HttpEntity<>(qIds, headers);
        ResponseEntity<List> response = restTemplate.exchange(
                questionServiceUrl + "/api/questions/by-ids",
                HttpMethod.POST,
                entity,
                List.class
        );
        return response.getBody() == null ? List.of() : response.getBody();
    }

    private List<Long> getQuestionIds(Long examId) {
        return examQuestionRepository.findByExamId(examId).stream()
                .map(ExamQuestion::getQuestionId)
                .toList();
    }
}

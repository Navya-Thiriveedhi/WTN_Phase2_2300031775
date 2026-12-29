package com.exam.assessment.service;

import com.exam.assessment.dto.AnswerInput;
import com.exam.assessment.dto.ExamSubmittedEvent;
import com.exam.assessment.dto.ProgrammingGradeInput;
import com.exam.assessment.model.ExamAttempt;
import com.exam.assessment.model.StudentAnswer;
import com.exam.assessment.repository.ExamAttemptRepository;
import com.exam.assessment.repository.StudentAnswerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AssessmentManagementService {

    private static final Logger log = LoggerFactory.getLogger(AssessmentManagementService.class);
    private static final String TOPIC = "exam-submitted";

    private final ExamAttemptRepository attemptRepo;
    private final StudentAnswerRepository answerRepo;
    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${services.exam-url}")
    private String examServiceUrl;

    @Value("${services.question-url}")
    private String questionServiceUrl;

    @Value("${internal.api-key}")
    private String internalApiKey;

    public AssessmentManagementService(ExamAttemptRepository attemptRepo,
                                       StudentAnswerRepository answerRepo,
                                       RestTemplate restTemplate,
                                       KafkaTemplate<String, String> kafkaTemplate,
                                       ObjectMapper objectMapper) {
        this.attemptRepo = attemptRepo;
        this.answerRepo = answerRepo;
        this.restTemplate = restTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    // Rule: One attempt per student per exam
    @Transactional
    public ExamAttempt startAttempt(Long examId, Long studentId, String email, String name, String authHeader) {
        if (attemptRepo.findByExamIdAndStudentId(examId, studentId).isPresent()) {
            throw new IllegalStateException("You have already attempted this exam. Only one attempt is allowed.");
        }

        Map<String, Object> exam = fetchExam(examId, authHeader);
        String examTitle = String.valueOf(exam.get("title"));
        Integer totalMarks = toInt(exam.get("totalMarks"), 0);

        ExamAttempt attempt = new ExamAttempt();
        attempt.setExamId(examId);
        attempt.setExamTitle(examTitle);
        attempt.setStudentId(studentId);
        attempt.setStudentEmail(email);
        attempt.setStudentName(name);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setStatus("IN_PROGRESS");
        attempt.setMaxMarks(totalMarks);
        return attemptRepo.save(attempt);
    }

    // Server-side MCQ evaluation + save programming answers without executing code + publish Kafka event
    @Transactional
    public ExamAttempt submitAttempt(Long attemptId, Long studentId, List<AnswerInput> answers, String authHeader) {
        ExamAttempt attempt = attemptRepo.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found: " + attemptId));

        if (!attempt.getStudentId().equals(studentId)) {
            throw new IllegalStateException("You can only submit your own attempt");
        }
        if (!attempt.getStatus().equals("IN_PROGRESS")) {
            throw new IllegalStateException("This exam attempt has already been submitted");
        }

        Map<String, Object> exam = fetchExam(attempt.getExamId(), authHeader);
        List<Long> qIds = toLongList(exam.get("questionIds"));
        List<Map<String, Object>> questionsWithAnswers = fetchInternalQuestions(qIds);

        // Map student answers by questionId
        Map<Long, AnswerInput> inputMap = new HashMap<>();
        if (answers != null) {
            for (AnswerInput a : answers) {
                inputMap.put(a.getQuestionId(), a);
            }
        }

        int mcqScore = 0;
        int maxMarks = 0;
        boolean hasProgramming = false;

        for (Map<String, Object> q : questionsWithAnswers) {
            Long qId = toLong(q.get("id"));
            String type = String.valueOf(q.get("questionType"));
            String correctOption = q.get("correctOption") == null ? null : String.valueOf(q.get("correctOption"));
            int marks = toInt(q.get("marks"), 1);
            maxMarks += marks;

            AnswerInput input = inputMap.get(qId);
            StudentAnswer sa = new StudentAnswer();
            sa.setAttemptId(attemptId);
            sa.setQuestionId(qId);
            sa.setQuestionType(type);
            sa.setMaxMarks(marks);

            if ("MCQ".equalsIgnoreCase(type)) {
                String selected = input == null || input.getSelectedOption() == null
                        ? null
                        : input.getSelectedOption().trim().toUpperCase();
                sa.setSelectedOption(selected);
                sa.setEvaluated(true);
                if (selected != null && correctOption != null && selected.equalsIgnoreCase(correctOption)) {
                    sa.setMarksAwarded(marks);
                    mcqScore += marks;
                } else {
                    sa.setMarksAwarded(0);
                }
            } else {
                // Programming question: store code text only; faculty grades manually
                hasProgramming = true;
                sa.setCodeAnswer(input == null ? "" : input.getCodeAnswer());
                sa.setMarksAwarded(0);
                sa.setEvaluated(false);
            }
            answerRepo.save(sa);
        }

        attempt.setMcqScore(mcqScore);
        attempt.setProgrammingScore(0);
        attempt.setTotalScore(mcqScore);
        attempt.setMaxMarks(maxMarks);
        attempt.setHasProgrammingQuestions(hasProgramming);
        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setStatus(hasProgramming ? "SUBMITTED" : "GRADED");
        attempt = attemptRepo.save(attempt);

        publishExamSubmittedEvent(attempt);
        return attempt;
    }

    public List<ExamAttempt> getMyAttempts(Long studentId) {
        return attemptRepo.findByStudentId(studentId);
    }

    public List<Map<String, Object>> getPendingProgrammingSubmissions() {
        List<ExamAttempt> attempts = attemptRepo.findByStatusAndHasProgrammingQuestionsTrue("SUBMITTED");
        List<Map<String, Object>> list = new ArrayList<>();
        for (ExamAttempt a : attempts) {
            List<StudentAnswer> progAnswers = answerRepo.findByAttemptId(a.getId()).stream()
                    .filter(ans -> "PROGRAMMING".equalsIgnoreCase(ans.getQuestionType()))
                    .toList();
            Map<String, Object> row = new HashMap<>();
            row.put("attempt", a);
            row.put("programmingAnswers", progAnswers);
            list.add(row);
        }
        return list;
    }

    // Faculty manually assigns marks to programming answers (no code execution)
    @Transactional
    public ExamAttempt gradeProgramming(Long attemptId, List<ProgrammingGradeInput> grades) {
        ExamAttempt attempt = attemptRepo.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found: " + attemptId));

        List<StudentAnswer> allAnswers = answerRepo.findByAttemptId(attemptId);
        Map<Long, Integer> gradeMap = new HashMap<>();
        for (ProgrammingGradeInput g : grades) {
            gradeMap.put(g.getQuestionId(), g.getMarksAwarded());
        }

        int progScore = 0;
        for (StudentAnswer sa : allAnswers) {
            if ("PROGRAMMING".equalsIgnoreCase(sa.getQuestionType())) {
                if (gradeMap.containsKey(sa.getQuestionId())) {
                    int award = Math.max(0, Math.min(gradeMap.get(sa.getQuestionId()), sa.getMaxMarks()));
                    sa.setMarksAwarded(award);
                    sa.setEvaluated(true);
                    answerRepo.save(sa);
                }
                progScore += sa.getMarksAwarded();
            }
        }

        attempt.setProgrammingScore(progScore);
        attempt.setTotalScore(attempt.getMcqScore() + progScore);
        attempt.setStatus("GRADED");
        attempt = attemptRepo.save(attempt);

        // Publish updated event so ResultService updates the result automatically
        publishExamSubmittedEvent(attempt);
        return attempt;
    }

    private void publishExamSubmittedEvent(ExamAttempt attempt) {
        ExamSubmittedEvent event = new ExamSubmittedEvent();
        event.setAttemptId(attempt.getId());
        event.setExamId(attempt.getExamId());
        event.setExamTitle(attempt.getExamTitle());
        event.setStudentId(attempt.getStudentId());
        event.setStudentEmail(attempt.getStudentEmail());
        event.setStudentName(attempt.getStudentName());
        event.setMcqScore(attempt.getMcqScore());
        event.setProgrammingScore(attempt.getProgrammingScore());
        event.setTotalScore(attempt.getTotalScore());
        event.setMaxMarks(attempt.getMaxMarks());
        event.setHasProgrammingQuestions(attempt.getHasProgrammingQuestions());
        event.setStatus(attempt.getStatus());
        event.setSubmittedAt(attempt.getSubmittedAt() == null ? LocalDateTime.now().toString() : attempt.getSubmittedAt().toString());

        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, String.valueOf(attempt.getId()), json);
            log.info("Published Kafka event to '{}' for attemptId={}", TOPIC, attempt.getId());
        } catch (Exception e) {
            log.error("Failed to publish Kafka event '{}': {}", TOPIC, e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchExam(Long examId, String authHeader) {
        HttpHeaders headers = new HttpHeaders();
        if (authHeader != null) {
            headers.set("Authorization", authHeader);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<Map> res = restTemplate.exchange(
                examServiceUrl + "/api/exams/" + examId,
                HttpMethod.GET,
                entity,
                Map.class
        );
        return res.getBody() == null ? Map.of() : res.getBody();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchInternalQuestions(List<Long> qIds) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Key", internalApiKey);
        HttpEntity<List<Long>> entity = new HttpEntity<>(qIds, headers);
        ResponseEntity<List> res = restTemplate.exchange(
                questionServiceUrl + "/api/questions/internal/by-ids",
                HttpMethod.POST,
                entity,
                List.class
        );
        return res.getBody() == null ? List.of() : res.getBody();
    }

    private Long toLong(Object obj) {
        return obj == null ? null : Long.parseLong(String.valueOf(obj));
    }

    private int toInt(Object obj, int def) {
        return obj == null ? def : Integer.parseInt(String.valueOf(obj));
    }

    private List<Long> toLongList(Object obj) {
        if (obj instanceof List<?> list) {
            return list.stream().map(this::toLong).toList();
        }
        return List.of();
    }
}

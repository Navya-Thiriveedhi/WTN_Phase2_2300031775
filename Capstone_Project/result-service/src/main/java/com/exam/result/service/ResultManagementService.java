package com.exam.result.service;

import com.exam.result.model.Result;
import com.exam.result.repository.ResultRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ResultManagementService {

    private final ResultRepository resultRepository;
    private final ObjectMapper objectMapper;

    public ResultManagementService(ResultRepository resultRepository, ObjectMapper objectMapper) {
        this.resultRepository = resultRepository;
        this.objectMapper = objectMapper;
    }

    // Called when Kafka event "exam-submitted" arrives
    public Result saveFromEventJson(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            Long attemptId = node.get("attemptId").asLong();

            // Update existing result if faculty re-graded programming answers
            Result result = resultRepository.findByAttemptId(attemptId).orElse(new Result());
            result.setAttemptId(attemptId);
            result.setExamId(node.get("examId").asLong());
            result.setExamTitle(node.get("examTitle").asText());
            result.setStudentId(node.get("studentId").asLong());
            result.setStudentEmail(node.get("studentEmail").asText());
            result.setStudentName(node.get("studentName").asText());
            result.setMcqScore(node.get("mcqScore").asInt());
            result.setProgrammingScore(node.get("programmingScore").asInt());
            result.setTotalScore(node.get("totalScore").asInt());
            result.setMaxMarks(node.get("maxMarks").asInt());

            double pct = result.getMaxMarks() > 0
                    ? Math.round((result.getTotalScore() * 10000.0) / result.getMaxMarks()) / 100.0
                    : 0.0;
            result.setPercentage(pct);
            result.setGrade(calculateGrade(pct));

            String eventStatus = node.get("status").asText();
            result.setStatus("SUBMITTED".equalsIgnoreCase(eventStatus)
                    ? "PENDING_MANUAL_GRADING"
                    : "PUBLISHED");
            result.setEvaluatedAt(LocalDateTime.now());
            return resultRepository.save(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process exam-submitted event: " + e.getMessage(), e);
        }
    }

    public List<Result> getResultsByStudent(Long studentId) {
        return resultRepository.findByStudentIdOrderByEvaluatedAtDesc(studentId);
    }

    public List<Result> getAllResults() {
        return resultRepository.findAll();
    }

    public Map<String, Object> getAnalytics(List<Result> results) {
        int totalExams = results.size();
        double avg = 0.0;
        double highest = 0.0;

        List<Map<String, Object>> scores = new ArrayList<>();
        for (Result r : results) {
            avg += r.getPercentage();
            if (r.getPercentage() > highest) {
                highest = r.getPercentage();
            }
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("examTitle", r.getExamTitle());
            point.put("percentage", r.getPercentage());
            point.put("totalScore", r.getTotalScore());
            point.put("maxMarks", r.getMaxMarks());
            point.put("studentName", r.getStudentName());
            scores.add(point);
        }

        if (totalExams > 0) {
            avg = Math.round((avg / totalExams) * 100.0) / 100.0;
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalExams", totalExams);
        data.put("averagePercentage", avg);
        data.put("highestPercentage", highest);
        data.put("scores", scores);
        return data;
    }

    private String calculateGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 40) return "D";
        return "F";
    }
}

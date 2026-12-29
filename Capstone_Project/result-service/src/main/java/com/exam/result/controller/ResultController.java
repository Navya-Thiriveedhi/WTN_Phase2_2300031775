package com.exam.result.controller;

import com.exam.result.model.Result;
import com.exam.result.service.ResultManagementService;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultManagementService service;

    public ResultController(ResultManagementService service) {
        this.service = service;
    }

    @GetMapping("/my-results")
    public List<Result> myResults(Authentication auth) {
        Claims claims = (Claims) auth.getCredentials();
        Long studentId = ((Number) claims.get("userId")).longValue();
        return service.getResultsByStudent(studentId);
    }

    @GetMapping("/analytics")
    public Map<String, Object> myAnalytics(Authentication auth) {
        Claims claims = (Claims) auth.getCredentials();
        Long studentId = ((Number) claims.get("userId")).longValue();
        return service.getAnalytics(service.getResultsByStudent(studentId));
    }

    @GetMapping
    public List<Result> allResults() {
        return service.getAllResults();
    }

    @GetMapping("/analytics/all")
    public Map<String, Object> allAnalytics() {
        return service.getAnalytics(service.getAllResults());
    }
}

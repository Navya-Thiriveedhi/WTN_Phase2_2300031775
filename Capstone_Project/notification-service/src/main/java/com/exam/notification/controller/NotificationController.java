package com.exam.notification.controller;

import com.exam.notification.model.Notification;
import com.exam.notification.service.NotificationManagementService;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationManagementService service;

    public NotificationController(NotificationManagementService service) {
        this.service = service;
    }

    @GetMapping("/my")
    public List<Notification> myNotifications(Authentication auth) {
        Claims claims = (Claims) auth.getCredentials();
        String role = claims.get("role", String.class);
        return service.getMyNotifications(auth.getName(), role);
    }

    @GetMapping
    public List<Notification> allNotifications() {
        return service.getAllNotifications();
    }
}

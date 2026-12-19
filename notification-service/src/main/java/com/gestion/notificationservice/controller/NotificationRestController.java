package com.gestion.notificationservice.controller;

import com.gestion.notificationservice.dto.CreerNotificationRequest;
import com.gestion.notificationservice.entities.Notification;
import com.gestion.notificationservice.security.JwtUtil;
import com.gestion.notificationservice.service.IServiceNotification;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationRestController {

    private final IServiceNotification serviceNotification;

    public NotificationRestController(IServiceNotification serviceNotification) {
        this.serviceNotification = serviceNotification;
    }

    // POST /api/notifications : ADMIN seulement
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notification notifier(@Valid @RequestBody CreerNotificationRequest demande) {
        return serviceNotification.notifier(demande);
    }

    // GET /api/notifications : mes notifications, les plus recentes d'abord
    @GetMapping
    public List<Notification> mesNotifications(@AuthenticationPrincipal Jwt jwt) {
        return serviceNotification.mesNotifications(JwtUtil.userId(jwt));
    }

    // PUT /api/notifications/1/lue
    @PutMapping("/{id}/lue")
    public Notification marquerLue(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        return serviceNotification.marquerLue(id, JwtUtil.userId(jwt));
    }
}
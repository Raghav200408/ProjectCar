package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.NotificationResponseDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;
    @GetMapping public List<NotificationResponseDTO> list(@AuthenticationPrincipal CustomUserDetails user) {
        return service.list(user.getUserId());
    }
    @GetMapping("/unread-count") public Map<String, Long> unreadCount(@AuthenticationPrincipal CustomUserDetails user) {
        return Map.of("count", service.unreadCount(user.getUserId()));
    }
    @PatchMapping("/{id}/read") public ResponseEntity<Void> markRead(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user) {
        service.markRead(id, user.getUserId());
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/read-all") public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal CustomUserDetails user) {
        service.markAllRead(user.getUserId());
        return ResponseEntity.noContent().build();
    }
}

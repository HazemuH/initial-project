package com.biomedilab.gateway.user.controller;

import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.common.web.wrapper.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserRepository userRepository;

    @GetMapping("/{id}/supervisor")
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSupervisor(@PathVariable("id") String id) {
        User user = userRepository.findById(id).orElse(null);
        String supervisorUserId = user != null ? user.getSupervisorUserId() : null;
        return ResponseEntity.ok(ApiResponse.success(Map.of("supervisorUserId", supervisorUserId), "OK"));
    }

    @GetMapping("/by-username/{username}/supervisor")
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSupervisorByUsername(@PathVariable("username") String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        String supervisorUserId = null;
        String supervisorUsername = null;
        if (user != null) {
            supervisorUserId = user.getSupervisorUserId();
            if (supervisorUserId == null || supervisorUserId.isBlank()) {
                supervisorUserId = user.getAlternateSupervisorUserId();
            }
            if (supervisorUserId != null && !supervisorUserId.isBlank()) {
                User sup = userRepository.findById(supervisorUserId).orElse(null);
                supervisorUsername = sup != null ? sup.getUsername() : null;
            }
        }
        return ResponseEntity.ok(ApiResponse.success(Map.of(
            "supervisorUserId", supervisorUserId,
            "supervisorUsername", supervisorUsername
        ), "OK"));
    }
}



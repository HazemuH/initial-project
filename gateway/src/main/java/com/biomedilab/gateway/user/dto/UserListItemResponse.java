package com.biomedilab.gateway.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserListItemResponse {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private List<String> roles;
    private LocalDateTime lastLoginAt;
    private UserAccountStatus status;
}



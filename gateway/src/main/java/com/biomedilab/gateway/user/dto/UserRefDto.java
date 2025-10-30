package com.biomedilab.gateway.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lightweight user reference for embedding relations (e.g., supervisor/alternate)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRefDto {
    private String id;
    private String username;
    private String fullName;
    private String email;
}



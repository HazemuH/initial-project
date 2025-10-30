package com.biomedilab.utility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Email Message DTO for notification service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {
    
    private String to;
    private String subject;
    private String template;
    private Map<String, Object> data;
    
    // Convenience methods
    public String to() {
        return to;
    }
    
    public String subject() {
        return subject;
    }
    
    public String template() {
        return template;
    }
    
    public Map<String, Object> data() {
        return data;
    }
} 
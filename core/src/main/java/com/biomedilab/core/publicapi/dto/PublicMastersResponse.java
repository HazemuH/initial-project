package com.biomedilab.core.publicapi.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PublicMastersResponse {
    private Map<String, List<Option>> data;

    @Data
    public static class Option {
        private String value;
        private String label;
    }
}



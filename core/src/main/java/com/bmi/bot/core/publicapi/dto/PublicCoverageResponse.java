package com.bmi.bot.core.publicapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class PublicCoverageResponse {
    private boolean covered;
    private String areaName;
    private List<BranchInfo> nearestBranches;

    @Data
    public static class BranchInfo {
        private String name;
        private String address;
        private String gmapsUrl;
    }
}



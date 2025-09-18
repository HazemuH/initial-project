package com.bmi.bot.core.publicapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class PublicApplicationStatusResponse {
    private String status;
    private String lastUpdateUtc;
    private List<TimelineItem> timeline;
    private RevisionInfo pendingRevision;

    @Data
    public static class TimelineItem {
        private String stepKey;
        private String status; // PENDING|SUCCESS|FAILED
        private String message;
        private String checkedAtUtc;
    }

    @Data
    public static class RevisionInfo {
        private String dueDateUtc;
        private List<RevisionItem> items;
    }

    @Data
    public static class RevisionItem {
        private String kind; // FIELD|DOC
        private String key;
        private String reason;
        private Boolean required;
    }
}



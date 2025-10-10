package com.bmi.bot.core.publicapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class PublicRevisionRequest {
    private List<Item> items;

    @Data
    public static class Item {
        private String kind; // FIELD|DOC
        private String key;
        private Object value; // for FIELD
        private String fileId; // for DOC
    }
}



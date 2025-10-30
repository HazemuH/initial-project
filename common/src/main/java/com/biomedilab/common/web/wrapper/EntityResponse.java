package com.biomedilab.common.web.wrapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EntityResponse {

    private List<Response> successEntities;

    private List<Response> failEntities;

    // Manual getters and setters since Lombok is not working
    public List<Response> getSuccessEntities() {
        return successEntities;
    }

    public void setSuccessEntities(List<Response> successEntities) {
        this.successEntities = successEntities;
    }

    public List<Response> getFailEntities() {
        return failEntities;
    }

    public void setFailEntities(List<Response> failEntities) {
        this.failEntities = failEntities;
    }
}

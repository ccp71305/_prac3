package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Component {
    private String name;
    private String runId;
    private String startTimestamp;
    private String endTimestamp;
    private String exitStatus;
    private List<Annotation> exceptions;
    private String startRunEventId;
    private String endRunEventId;
    private String workspaceFileUrl;
    private List<KeyValue> tokens = new ArrayList<>();

    public void addTokens(KeyValue keyValue) {
        tokens.add(keyValue);
    }
}


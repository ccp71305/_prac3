package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Component {
    @JsonIgnore
    private String runId;
    private String name;
    private String startTimestamp;
    private String endTimestamp;
    private String exitStatus;
    private String bucket;
    @JsonIgnore
    private List<Annotation> exceptions = new ArrayList<Annotation>();

}


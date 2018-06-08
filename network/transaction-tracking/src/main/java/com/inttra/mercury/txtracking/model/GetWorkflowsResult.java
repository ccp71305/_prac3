package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetWorkflowsResult {
    private int total;
    private int from;
    private int size;
    private List workflows;
}
package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetWorkflowsTextSearchRequest {
    private String search;
    private int from;
    private int size;
}

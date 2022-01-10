package com.inttra.mercury.txtracking.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetWorkflowDetailsResult {
    private Map workflow;
}

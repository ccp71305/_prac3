package com.inttra.mercury.ums.model.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorSelection {
    private String appRefId;
    private String workflowId;
    private List<ErrorSelectionAttribute> attributes;
}


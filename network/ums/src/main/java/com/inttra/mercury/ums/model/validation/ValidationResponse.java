package com.inttra.mercury.ums.model.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ValidationResponse {

    @NonNull
    @Valid
    private String appRefId;

    @NonNull
    @Valid
    private String workflowId;

    @NonNull
    @Valid
    private List<ValidationResponseAttributeSelection> attributes;
}

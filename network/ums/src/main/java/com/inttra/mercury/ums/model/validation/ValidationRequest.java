package com.inttra.mercury.ums.model.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@EqualsAndHashCode
public class ValidationRequest {

    @Valid
    @NonNull
    private String appRefId;

    @Valid
    @NonNull
    private String workflowId;

    @Valid
    @NonNull
    private List<ValidationRequestAttributeSelection> attributes;
}

package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@ApiModel
public class Reference {
    private ReferenceType referenceType;
    private String referenceValue;
}

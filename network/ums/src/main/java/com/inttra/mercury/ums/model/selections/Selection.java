package com.inttra.mercury.ums.model.selections;

import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
@Builder
public class Selection {

    @NonNull
    @Valid
    private String appRefId;

    @NonNull
    @Valid
    private String workflowId;

    @NonNull
    @Valid
    private List<AttributeSelection> attributes;
}

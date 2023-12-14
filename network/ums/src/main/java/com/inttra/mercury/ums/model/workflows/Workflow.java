package com.inttra.mercury.ums.model.workflows;

import com.inttra.mercury.ums.model.attribute.Attribute;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
public class Workflow {

    @NonNull
    @Valid
    private String id;

    @NonNull
    @Valid
    private String displayName;

    private String description;

    @NonNull
    @Valid
    private boolean required;

    @NonNull
    @Valid
    private boolean multipleSelections;

    @NonNull
    @Valid
    private boolean admin;

    private List<Attribute> attributes;
}

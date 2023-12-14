package com.inttra.mercury.ums.model.attribute;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import jakarta.validation.Valid;


@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
public class Attribute {
    @NonNull
    @Valid
    private String id;

    @NonNull
    @Valid
    private String displayName;

    private String description;

    private String dependsOn;

    @NonNull
    @Valid
    private boolean required;
}

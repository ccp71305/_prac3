package com.inttra.mercury.sso.ums.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
public class Attribute {
    @NotNull
    @NotEmpty
    private String id;

    @NotNull
    @NotEmpty
    private String displayName;

    private String description;

    private String dependsOn;

    @NotNull
    @NotEmpty
    private boolean required;
}

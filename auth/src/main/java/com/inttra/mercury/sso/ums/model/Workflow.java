package com.inttra.mercury.sso.ums.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
public class Workflow {

    @NotEmpty
    @NotNull
    private String id;

    @NotEmpty
    @NotNull
    private String displayName;

    private String description;

    @NotEmpty
    @NotNull
    private boolean required;

    @NotEmpty
    @NotNull
    private boolean multipleSelections;

    @NotEmpty
    @NotNull
    private boolean admin;

    private List<Attribute> attributes;
}

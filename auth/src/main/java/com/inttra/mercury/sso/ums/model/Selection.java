package com.inttra.mercury.sso.ums.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
public class Selection {

    @NotNull
    @NotEmpty
    private String appRefId;

    @NotNull
    @NotEmpty
    private String workflowId;

    @NotNull
    private List<AttributeSelection> attributes;
}

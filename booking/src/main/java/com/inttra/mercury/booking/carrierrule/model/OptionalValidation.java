package com.inttra.mercury.booking.carrierrule.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class OptionalValidation {

    @Valid
    @NotNull
    private Integer inttraCompanyId;

    @Valid
    @NotNull
    private ModuleType moduleType;

    private String ruleName;

    private List<Condition> conditions = new ArrayList<Condition>();

    private ConditionOperator conditionOperator;

    private RuleParameters ruleParameters;

    private String validationType;
}

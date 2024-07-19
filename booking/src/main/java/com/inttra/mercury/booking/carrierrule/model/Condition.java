package com.inttra.mercury.booking.carrierrule.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class Condition {

    @NotNull
    private TargetType targetType;

    @NotNull
    private Operator operator;

    @NotNull
    private ValueType valueType;

    @NotEmpty
    private List<String> values;

}

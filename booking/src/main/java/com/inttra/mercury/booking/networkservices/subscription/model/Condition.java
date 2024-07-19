package com.inttra.mercury.booking.networkservices.subscription.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.condition.Operator;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Condition extends com.inttra.mercury.condition.Condition<TargetType, ValueType> {

    @Builder(builderMethodName = "bookingConditionBuilder")
    public Condition(TargetType targetType, Operator operator, ValueType valueType, List<String> values) {
        super(targetType, operator, valueType, values);
    }
}

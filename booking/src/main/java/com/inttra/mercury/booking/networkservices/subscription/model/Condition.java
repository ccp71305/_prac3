package com.inttra.mercury.booking.networkservices.subscription.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Condition {
    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private List<String> values;

}

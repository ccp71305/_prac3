package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Builder
public class Condition {

    protected static final String STR_EMPTY = "";
    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private List<String> values;
}

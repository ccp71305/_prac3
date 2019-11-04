package com.inttra.mercury.booking.preferences;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Slf4j
class PreferenceEvaluator {

    private String bookerInttraCompanyId;

    private String bookerCountryCode;

    private boolean evaluateOperator(String sourceValue, Operator operator, List<String> configuredValues) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }
        switch (operator) {
            case EQ:
            case IN:
                return configuredValues.contains(sourceValue);
            case CONTAINS:
                return configuredValues.stream().anyMatch(sourceValue::contains);
            case NOT_EQ:
            case NOT_IN:
                return !configuredValues.contains(sourceValue);
            case STARTS_WITH:
                return configuredValues.stream().anyMatch(sourceValue::startsWith);
            default:
                log.warn("Operator:  " + operator.name() + " is not supported");
                return false;
        }
    }

    boolean evaluateConditions(List<Condition> conditions, ConditionOperator conditionOperator) {
        if (conditions == null) {
            return true;
        } else {
            if (ConditionOperator.AND.equals(conditionOperator)) {
                for (Condition condition : conditions) {
                    if (!evaluateCondition(condition)) {
                        return false;
                    }
                }
                return true;
            } else if (ConditionOperator.OR.equals(conditionOperator)) {
                for (Condition condition : conditions) {
                    if (evaluateCondition(condition)) {
                        return true;
                    }
                }
                return false;
            } else {
                log.warn("Condition Operator:  " + conditionOperator.name() + " is not supported");
                return false;
            }
        }
    }

    private boolean evaluateCondition(Condition condition) {
        switch (condition.getTargetType()) {
            case BOOKER:
                return evaluateBookerCompanyId(condition);
            case BOOKERS_LOCATION:
            case SUBMITTER_LOCATION:
                return evaluateBookerLocation(condition);
            default:
                log.warn("Target type:  " + condition.getTargetType().name() + " is not supported");
                return false;
        }

    }

    private boolean evaluateBookerCompanyId(Condition condition) {
        if (condition.getValueType().equals(ValueType.INTTRA_COMPANY_ID)) {
            return evaluateOperator(this.bookerInttraCompanyId, condition.getOperator(), condition.getValues());
        }
        log.warn("Value type:  " + condition.getValueType().name() + " is not supported");
        return false;
    }

    private boolean evaluateBookerLocation(Condition condition) {
        if (condition.getValueType().equals(ValueType.COUNTRY_CODE)) {
            return evaluateOperator(this.bookerCountryCode, condition.getOperator(), condition.getValues());
        }
        log.warn("Value type:  " + condition.getValueType().name() + " is not supported");
        return false;
    }

}

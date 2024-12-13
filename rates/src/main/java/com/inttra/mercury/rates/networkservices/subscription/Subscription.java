package com.inttra.mercury.rates.networkservices.subscription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.condition.Condition;
import com.inttra.mercury.condition.ConditionOperator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {
    private String hashKey;
    private Integer inttraCompanyId;
    private String ediId;
    private String moduleType;
    private String name;
    private String groupName;
    private Integer priority;
    private List<Condition> conditions;
    private ConditionOperator conditionOperator;
    private List<Action> actions;
    private Map<String, String> preferences;
    private Boolean activeFlag;
    private List<Customization> customizations;

    public List<Action> getEDIActions(){
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EDI))
                .collect(Collectors.toList());
    }

    public List<Action> getEDIAndSQSActions(){
        return actions.stream()
                .filter(action -> (action.getActionType().equals(ActionType.EDI) ||action.getActionType().equals(ActionType.EDI_WEBHOOK) ||action.getActionType().equals(ActionType.SQS)))
                .collect(Collectors.toList());
    }

    public List<Action> getEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EMAIL))
                .collect(Collectors.toList());
    }

    public List<Action> getErrorEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.ERROR_EMAIL))
                .collect(Collectors.toList());
    }

    public List<Action> getAperakActions(){
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.APERAK_EDI))
                .collect(Collectors.toList());
    }

    public boolean hasWatermillAperak() {

        return actions.stream().anyMatch(action->action.getActionType()==ActionType.APERAK_WATERMILL);
    }

    public List<Action> getWatermillAperakActions() {

        return actions.stream().filter(action->action.getActionType()==ActionType.APERAK_WATERMILL)
                .collect(Collectors.toList());

    }

    public ConditionOperator getConditionOperator() {
        return conditionOperator == null ? ConditionOperator.AND : conditionOperator;
    }

    public List<Condition> getConditions(){
        return this.conditions == null ?  Collections.emptyList() : this.conditions;
    }

    public Boolean getActiveFlag() {
        return activeFlag == null ? true : activeFlag;
    }

    public List<Action> getWebHookActions() {
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.WEBHOOK))
                .collect(Collectors.toList());
    }

}

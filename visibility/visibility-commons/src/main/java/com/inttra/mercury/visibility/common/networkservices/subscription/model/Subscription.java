package com.inttra.mercury.visibility.common.networkservices.subscription.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Condition;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Customization;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @JsonIgnore
    public List<Action> getEDIActions(){
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EDI))
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public List<Action> getEDIAndEDIWebHookActions(){
        return actions.stream()
                .filter(action -> (action.getActionType().equals(ActionType.EDI) ||action.getActionType().equals(ActionType.EDI_WEBHOOK)))
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public List<Action> getEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EMAIL))
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public List<Action> getErrorEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.ERROR_EMAIL))
                .collect(Collectors.toList());
    }

    public ConditionOperator getConditionOperator() {
        return conditionOperator == null ? ConditionOperator.AND : conditionOperator;
    }

    public Boolean getActiveFlag() {
        return activeFlag == null ? true : activeFlag;
    }

    @JsonIgnore
    public List<Action> getWebHookActions() {
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.WEBHOOK))
                .collect(Collectors.toList());
    }

}


package com.inttra.mercury.booking.networkservices.subscription.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {
    private Integer inttraCompanyId;
    private String moduleType;
    private String contextCode;
    private List<Condition> conditions;
    private List<Action> actions;
    private boolean convertContainerCodes;

    public List<Action> getEDIActions(){
        return actions.stream()
            .filter(action -> action.getActionType().equals(ActionType.EDI))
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
}

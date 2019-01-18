package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription implements Serializable {

    private String hashKey;
    private Integer inttraCompanyId;
    private String moduleType;
    private List<Condition> conditions;
    private List<Action> actions;
    private Map<String, String> preferences;
    private Boolean activeFlag;

    public List<Action> getEDIActions() {
        return actions.stream()
                .filter(action -> ActionType.EDI.name().equalsIgnoreCase(action.getActionType()))
                .collect(Collectors.toList());
    }
}

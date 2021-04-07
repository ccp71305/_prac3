package com.inttra.mercury.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Action {
    private ActionType actionType;
    private String refId;
    private List<ActionParameter> actionParameters;
    private String ediId;
    private String envelope;
    private Boolean secure;
}

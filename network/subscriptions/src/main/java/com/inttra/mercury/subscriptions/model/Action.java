package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Action {

    private TargetType targetType;

    private ActionType actionType;

}

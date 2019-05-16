package com.inttra.mercury.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Action {
    private ActionType actionType;
    private String refId;
    private ActionParameter actionParameter;
}

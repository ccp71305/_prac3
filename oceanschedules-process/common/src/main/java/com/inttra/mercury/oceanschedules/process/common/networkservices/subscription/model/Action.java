package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Action {
    private String actionType;
    private String refId;
}

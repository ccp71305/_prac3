package com.inttra.mercury.auth.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContextSwitchRequest {
    private Integer switchCompanyId;
    private String switchLoginName;
    private ContextSwitchType contextSwitchType;
    private Integer switchUserId;
}

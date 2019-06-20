package com.inttra.mercury.auth.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
public class ContextSwitchRequest {
    private Integer switchCompanyId;
    private String switchLoginName;
    private ContextSwitchType contextSwitchType;
    private Integer switchUserId;
}

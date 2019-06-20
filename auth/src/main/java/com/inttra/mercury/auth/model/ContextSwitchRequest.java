package com.inttra.mercury.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContextSwitchRequest {
    private Integer switchCompanyId;
    private String switchLoginName;
    private ContextSwitchType contextSwitchType;
    private Integer switchUserId;
}

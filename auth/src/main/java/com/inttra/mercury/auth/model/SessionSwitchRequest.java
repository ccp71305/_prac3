package com.inttra.mercury.auth.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionSwitchRequest {
    private Integer sessionCompanyId;
    private String sessionLoginName;
    private SessionSwitchType sessionSwitchType;
}

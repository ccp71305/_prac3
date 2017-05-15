package com.inttra.mercury.authentication.ptui;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class ResponseContent {
    private OboInfo oboInfo;
    private String sessionKey;
    private Integer currentUserId;
    private UserInfo userInfo;
    private UserAccess userAccess;
}

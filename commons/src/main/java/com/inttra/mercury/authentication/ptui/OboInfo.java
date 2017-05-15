package com.inttra.mercury.authentication.ptui;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class OboInfo {
    private Integer oboUserId;
    private Integer oboCompanyId;
    private String oboUserName;
    private String oboCompanyName;
    private String oboActivityId;
}

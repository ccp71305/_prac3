package com.inttra.mercury.auth.ptui;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class PermissionScope {
    private Integer permissionId;
    private Integer highestScope;
}

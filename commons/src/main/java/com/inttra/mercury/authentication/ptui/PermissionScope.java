package com.inttra.mercury.authentication.ptui;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class PermissionScope {
    private String permission;
    private String highestScope;
}

package com.inttra.mercury.auth.providers.ptui.model;

import lombok.Data;

import java.util.List;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class ResourcePermission {
    private String resourceId;
    private List<PermissionScope> permissionScopeList;
    private List<String> permissionIdList;
}

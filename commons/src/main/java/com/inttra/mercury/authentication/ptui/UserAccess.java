package com.inttra.mercury.authentication.ptui;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserAccess {
    @JsonProperty(value = "bkactSubscription")
    private Boolean bkactSubscription;

    @JsonProperty(value = "bK2ServiceSubscription")
    private Boolean bK2ServiceSubscription;

    @JsonProperty(value = "userRoles")
    private List<String> userRoles;

    @JsonProperty(value = "resourcePermissions")
    private List<ResourcePermission> resourcePermissions;
}

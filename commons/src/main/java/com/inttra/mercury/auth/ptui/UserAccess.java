package com.inttra.mercury.auth.ptui;

import lombok.Data;

import java.util.List;

@Data
public class UserAccess {
        private Boolean bkactSubscription;
        private Boolean bk2ServiceSubscription;
        private List<Integer> userRoles;
        private List<ResourcePermission> resourcePermissions;
}

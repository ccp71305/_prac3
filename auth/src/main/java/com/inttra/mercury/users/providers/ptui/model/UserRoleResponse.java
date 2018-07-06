package com.inttra.mercury.users.providers.ptui.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleResponse {
    List<PTUIRole> existingRoles;
    List<PTUIRole> possibleRoles;
    List<PTUIRole> newRoles;
    Integer userId;
    Integer companyId;
    Integer loggedInUserId;
    Integer loggedInCompanyId;
    Boolean isPrivileged;
}

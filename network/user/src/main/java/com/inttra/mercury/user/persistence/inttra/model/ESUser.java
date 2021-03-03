package com.inttra.mercury.user.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ESUser {

    private long userId;
    private long contactId;
    private String loginName;
    private String password;
    private String passwordStatusCode = "TEMP";
    private String accountStatus;
}


package com.inttra.mercury.vas.model.hapaglloyd.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequest {
    private String userId;
    private String orgUnit;
    private String password;
}

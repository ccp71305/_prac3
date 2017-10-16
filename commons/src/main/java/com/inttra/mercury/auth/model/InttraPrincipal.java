package com.inttra.mercury.auth.model;

import lombok.Data;

import java.security.Principal;
import java.util.Set;

@Data
public abstract class InttraPrincipal implements Principal {

    private Integer networkParticipantId;

    private Integer companyId;

    private Set<String> roles;

    public InttraPrincipal() {
    }
}

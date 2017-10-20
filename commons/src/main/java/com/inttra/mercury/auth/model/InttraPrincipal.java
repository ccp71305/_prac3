package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.security.Principal;
import java.util.Set;

@Data
public class InttraPrincipal implements Principal {

    private Integer networkParticipantId;

    private Integer companyId;

    private Set<String> roles;

    public InttraPrincipal() {
    }

    @Override
    public String getName() {
        return null;
    }
}

package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.security.Principal;
import java.util.Set;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InttraPrincipal implements Principal {

    private Integer networkParticipantId;

    private String id;

    private String channel;

    private String principalType;

    private Integer companyId;

    private Set<String> roles;
    
    private String companyName;

    public InttraPrincipal() {
    }

    @Override
    public String getName() {
        return null;
    }
    
    public String calcFullName() {
    	return getName();
    }
}

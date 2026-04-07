package com.inttra.mercury.alliancepartner.resources;

import com.inttra.mercury.alliancepartner.services.AlliancePartnerService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Singleton
@Path("/alliance-partner")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AlliancePartnerResource {

    private final AlliancePartnerService alliancePartnerService;

    @Inject
    public AlliancePartnerResource(AlliancePartnerService alliancePartnerService) {
        this.alliancePartnerService = alliancePartnerService;
    }

    public AlliancePartnerService getAlliancePartnerService() {
        return alliancePartnerService;
    }
}

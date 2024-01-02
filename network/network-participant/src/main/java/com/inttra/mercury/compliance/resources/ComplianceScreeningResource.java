package com.inttra.mercury.compliance.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Singleton
@Path("/participant/compliance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComplianceScreeningResource {

    private ComplianceScreeningService complianceScreeningService;

    @Inject
    public ComplianceScreeningResource(ComplianceScreeningService complianceScreeningService) {
        this.complianceScreeningService = complianceScreeningService;
    }


    @POST
    @Path("/")
    public NPComplianceResponse doCompliance(@Valid @NotNull NPComplianceRequest npComplianceRequest) {
        return complianceScreeningService.doCompliance(npComplianceRequest);
    }
}

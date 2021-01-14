package com.inttra.mercury.compliance.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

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

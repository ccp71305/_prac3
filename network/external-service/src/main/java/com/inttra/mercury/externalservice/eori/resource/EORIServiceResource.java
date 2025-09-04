package com.inttra.mercury.externalservice.eori.resource;

import com.google.inject.Inject;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.service.EORIValidationService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;

@Path("/externalservice/eori")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EORIServiceResource {

    private EORIValidationService eoriValidationService;
    private static final int MAX_EORI_SET_SIZE = 95;

    @Inject
    public EORIServiceResource(EORIValidationService eoriValidationService) {
        this.eoriValidationService = eoriValidationService;
    }

    /**
     * Validates a Set of EORI numbers using the EU SOAP validation service.
     * Returns a Set for uniqueness, order is not guaranteed.
     * @param eoriSet set of EORI numbers to validate
     * @return Set of validation results
     */
    @POST
    @Path("/validate")
    @Produces(MediaType.APPLICATION_JSON)
    public Set<EORIDetails> validateEORIList(Set<String> eoriSet) {
        if (eoriSet == null || eoriSet.isEmpty()) {
            throw new BadRequestException("EORI set must not be empty");
        }
        if (eoriSet.size() > MAX_EORI_SET_SIZE) {
            throw new BadRequestException("EORI set size must not exceed " + MAX_EORI_SET_SIZE);
        }
        return new HashSet<>(eoriValidationService.validateEORIList(eoriSet));
    }
}

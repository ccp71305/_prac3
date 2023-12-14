package com.inttra.mercury.optionalvalidations.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.service.OptionalValidationsService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/optionalvalidations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class OptionalValidationResource {

    private OptionalValidationsService optionalValidationsService;

    @Inject
    public OptionalValidationResource(OptionalValidationsService optionalValidationsService) {
        this.optionalValidationsService = optionalValidationsService;
    }


    @PUT
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public OptionalValidation createOrUpdate(@Context SecurityContext secContxt, @Valid OptionalValidation optionalValidation) {
        return optionalValidationsService.createOrUpdate((InttraPrincipal) secContxt.getUserPrincipal(), optionalValidation);
    }


    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public List<OptionalValidation> getOptionalValidations(@PathParam("moduleType") @NotNull String module,
                                                           @PathParam("inttraCompanyId") Integer inttraCompanyId,
                                                           @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return optionalValidationsService.findOptionalValidation(moduleType, inttraCompanyId,
                includeInactive == null ? false : includeInactive.booleanValue());
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}/list")
    public List<String> listRules(@PathParam("moduleType") @NotNull String module,
                                         @PathParam("inttraCompanyId") Integer inttraCompanyId,
                                         @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return optionalValidationsService.listRules(moduleType, inttraCompanyId,
                includeInactive == null ? false : includeInactive.booleanValue());
    }

    @GET
    @Timed
    @Path("/{hashKey}")
    public OptionalValidation findOptionalValidationByHashKey(@PathParam("hashKey") @NotNull String hashKey) {
        Optional<OptionalValidation> optionalValidation = optionalValidationsService.findByHashKey(hashKey);
        return optionalValidation.orElseThrow(() -> new NotFoundException(hashKey));
    }

    @DELETE
    @Timed
    @Path("/{hashKey}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteOptionalValidation(@PathParam("hashKey") @NotNull String hashKey){
        try {
            optionalValidationsService.deleteOptionalValidation(hashKey);
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException(e);
        }
    }


    @GET
    @Timed
    @Path("/updateStatus/{hashKey}/{activeFlag}")
    public OptionalValidation updateStatus(@Context SecurityContext securityContext, @PathParam("hashKey") String hashKey,
                                           @PathParam("activeFlag") String activeFlag) {
        try {
            Boolean activeFlagValue = Boolean.valueOf(activeFlag);
            return optionalValidationsService.updateActiveFlag((InttraPrincipal) securityContext.getUserPrincipal(), hashKey, activeFlagValue);
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @GET
    @Timed
    @Path("/definitions")
    public List<OptionalValidationDefinition> getOptionalValidationDefinitions() {
        return optionalValidationsService.getOptionalValidationDefinitions();
    }


}

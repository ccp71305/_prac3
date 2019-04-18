package com.inttra.mercury.booking.carrierrule.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.model.CreateCarrierRuleRequest;
import com.inttra.mercury.booking.carrierrule.service.ConfigurationService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import java.util.List;
import java.util.Set;
import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import org.hibernate.validator.constraints.NotEmpty;

@Path("/configuration")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Configuration API")
public class ConfigurationResource {

    private ConfigurationService configurationService;

    @Inject
    public ConfigurationResource(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @GET
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @Path("/rule")
    @ApiOperation(value = "List all available rules", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Set<String> getOptionalValidationRuleNames(@Context SecurityContext secCtx) {

        return configurationService.getOptionalValidationRuleNames();
    }

    @GET
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @Path("/{carrierId}/rule")
    @ApiOperation(value = "List all rules configured for the specified carrier", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public List<CarrierRule> getCarrierRules(
        @Context SecurityContext secCtx,
        @NotEmpty @PathParam("carrierId") String carrierId) {

        return configurationService.getCarrierRules(carrierId);
    }

    @GET
    @Timed
    @Path("/{carrierId}/list")
    @ApiOperation(value = "List all rules configured for the specified carrier")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public List<String> listCarrierRules(@Context SecurityContext secCtx, @NotNull @NotEmpty @PathParam("carrierId") String carrierId) {
        return configurationService.listCarrierRules(carrierId);
    }

    @DELETE
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @Path("/{carrierId}/rule/{ruleId}")
    @ApiOperation(value = "Delete the specified rule for the specified carrier", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public void deleteCarrierRule(
        @Context SecurityContext secCtx,
        @NotEmpty @PathParam("carrierId") String carrierId,
        @NotEmpty @PathParam("ruleId") String ruleId) {

        InttraPrincipal actor = (InttraPrincipal) secCtx.getUserPrincipal();
        try {
            configurationService.deleteCarrierRule(actor, carrierId, ruleId);
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @POST
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @Path("/{carrierId}/rule")
    @ApiOperation(value = "Configure a rule for the specified carrier", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public CarrierRule createCarrierRule(
        @Context SecurityContext secCtx,
        @NotEmpty @PathParam("carrierId") String carrierId,
        @NotNull @Valid CreateCarrierRuleRequest req) {

        InttraPrincipal actor = (InttraPrincipal) secCtx.getUserPrincipal();
        return configurationService.createCarrierRule(actor, carrierId, req.getRuleName(), req.getConditions(), req.getParameters());
    }

}

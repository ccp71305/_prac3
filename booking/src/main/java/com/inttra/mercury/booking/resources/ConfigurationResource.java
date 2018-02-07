package com.inttra.mercury.booking.resources;

import java.util.List;
import java.util.Set;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.CarrierRule;
import com.inttra.mercury.booking.service.ConfigurationService;

@Path("/configuration")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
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
	public Set<String> getOptionalValidationRuleNames(@Context SecurityContext secCtx) {
		return configurationService.getOptionalValidationRuleNames();
	}
	
	@GET
	@Timed
	@RolesAllowed({"BOOKING_ADMIN"})
	@Path("/{carrierId}/rule")
	public List<CarrierRule> getCarrierRules(@Context SecurityContext secCtx, @NotNull @NotEmpty @PathParam("carrierId") String carrierId) { 
		return configurationService.getCarrierRules(carrierId);
	}
	
	@DELETE
	@Timed
	@RolesAllowed({"BOOKING_ADMIN"})
	@Path("/{carrierId}/rule/{ruleId}")
	public Response deleteCarrierRule(@Context SecurityContext secCtx, 
			@NotNull @NotEmpty @PathParam("carrierId") String carrierId, 
			@NotNull @NotEmpty @PathParam("ruleId") String ruleId) {
		InttraPrincipal actor = (InttraPrincipal)secCtx.getUserPrincipal();
		configurationService.deleteCarrierRule(actor, carrierId, ruleId);
		return Response.ok().build();
	}
	
	@POST
	@Timed
	@RolesAllowed({"BOOKING_ADMIN"})
	@Path("/{carrierId}/rule")
	public CarrierRule createCarrierRule(@Context SecurityContext secCtx, 
			@NotNull @NotEmpty @PathParam("carrierId") String carrierId,
			@NotNull @Valid CreateCarrierRuleRequest req) {
		InttraPrincipal actor = (InttraPrincipal)secCtx.getUserPrincipal();
		return configurationService.createCarrierRule(actor, carrierId, req.getRuleName(), req.getConditions());
	}
	
}

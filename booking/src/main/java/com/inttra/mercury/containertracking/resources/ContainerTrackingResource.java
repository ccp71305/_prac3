package com.inttra.mercury.containertracking.resources;

import java.util.List;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.containertracking.model.Container;
import com.inttra.mercury.containertracking.service.ContainerTrackingService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Path("/containertracking/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Container Tracking API")
public class ContainerTrackingResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

	private ContainerTrackingService containerTrackingService;
	
	@Inject
	public ContainerTrackingResource(ContainerTrackingService containerTrackingService) {
		this.containerTrackingService = containerTrackingService;
	}
	
	@GET
	@Path("/booking/{inttraReferenceNumber}")
	@ApiOperation(value = "Fetch all containers and associated events for a given booking")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Container> findByInttraReferenceNumber(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber) throws Exception {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		List<Container> containers = containerTrackingService.getContainers(actor, inttraReferenceNumber); 
		if (containers != null) {
			return containers;
		}
		else {
			throw new NotFoundException(
					messages.resolveMessage(
							"bookingNotFound",
							MessageSupport.newELContext("bookingId", inttraReferenceNumber)));
		}
	}

	@GET
	@Path("/booking/{inttraReferenceNumber}/container/{equipmentId}")
	@ApiOperation(value = "Fetch a single container and associated events for a given booking")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public Container findByInttraReferenceNumberAndEquipmentId(@Context SecurityContext sc, 
			@NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber, 
			@NotNull @NotEmpty @PathParam("equipmentId") String equipmentId) throws Exception {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		Container container = containerTrackingService.getContainer(actor, inttraReferenceNumber, equipmentId);
		if (container != null) {
			return container;
		}
		else {
			throw new NotFoundException(
					messages.resolveMessage(
							"bookingNotFound",
							MessageSupport.newELContext("bookingId", inttraReferenceNumber)));
		}
	}

}

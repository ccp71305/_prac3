package com.inttra.mercury.booking.template;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.service.TemplateService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Path("/template")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Template API")
public class TemplateResource {
	
	public enum FilterMode { CARRIER_ID, PORT_OF_DISCHARGE_LOCATION_CODE };
	
	private TemplateService templateService;

	@Inject
	public TemplateResource(TemplateService templateService) {
		this.templateService = templateService;
	}

	@GET
    @ApiOperation(value = "List all availabile templates, optionally filtering the results")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public List<TemplateSummary> listTemplates(@Context SecurityContext secCtx, 
			@QueryParam("filterMode") FilterMode filterMode, 
			@QueryParam("filterValue") String filterValue) {
		User actor = (User)secCtx.getUserPrincipal();
		if (filterMode == FilterMode.CARRIER_ID) {
			try {
				return templateService.getTemplates(actor, Optional.of(Integer.parseInt(filterValue)), Optional.empty());
			}
			catch (NumberFormatException e) {
				return Collections.emptyList();
			}
		}
		else if (filterMode == FilterMode.PORT_OF_DISCHARGE_LOCATION_CODE) {
			return templateService.getTemplates(actor, Optional.empty(), Optional.of(filterValue));
		}
		else {
			return templateService.getTemplates(actor, Optional.empty(), Optional.empty());
		}
	}
	
	@GET
	@Path("/{name}")
    @ApiOperation(value = "Get a specific template by its name")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public Template getTemplate(@Context SecurityContext secCtx, 
			@NotEmpty @NotNull @PathParam("name") String name) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.getTemplate(actor, name).orElseThrow(() -> new NotFoundException(name));
	}
	
	@POST
	@ApiOperation(value = "Save the named template, creating it if it doesen't already exist. Returns the summarized data from the template.")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public TemplateSummary saveTempalte(@Context SecurityContext secCtx, 
			@NotNull @Valid SaveTemplateRequest request) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.saveTemplate(actor, request.getName(), 
				request.getData(), request.getCarrierId(), request.getPortOfDischargeLocationCode());
	}
	
	@DELETE
	@Path("/{name}")
	@ApiOperation(value = "Delete the named template")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public void deleteTemplate(@Context SecurityContext secCtx, 
			@NotEmpty @NotNull @PathParam("name") String name) throws DBRecordNotFoundException {
		User actor = (User)secCtx.getUserPrincipal();
		templateService.deleteTemplate(actor, name);
	}

	
}

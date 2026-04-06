package com.inttra.mercury.booking.template;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.service.TemplateService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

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
		
	private TemplateService templateService;

	@Inject
	public TemplateResource(TemplateService templateService) {
		this.templateService = templateService;
	}

	@GET
    @ApiOperation(value = "List all availabile templates")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public List<TemplateSummary> listTemplates(@Context SecurityContext secCtx) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.listTemplates(actor);
	}
	
	@GET
	@Path("/{name}")
    @ApiOperation(value = "Get a specific template by its name")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public Template getTemplate(@Context SecurityContext secCtx, 
			@NotEmpty @NotNull @PathParam("name") String name) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.getTemplate(actor, name);
	}
	
	@PUT
	@Path("/{name}")
	@ApiOperation(value = "Save the named template, creating it if it doesen't already exist. Returns the summarized data from the template.")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public TemplateSummary saveTemplate(@Context SecurityContext secCtx,
			@NotNull @NotEmpty @PathParam("name") String name,
			@NotNull @Valid SaveTemplateRequest request) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.saveTemplate(actor, name,
				request.getData(), request.getCarrierId(), request.getPortOfDischargeLocationCode(),
				request.getFormatVersion());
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

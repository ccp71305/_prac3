package com.inttra.mercury.booking.template;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.service.TemplateService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import java.util.List;
import java.util.Optional;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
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
	
	private TemplateService templateService;

	@Inject
	public TemplateResource(TemplateService templateService) {
		this.templateService = templateService;
	}

	@GET
    @ApiOperation(value = "List all availabile templates, optionally filtering to those created by the current user")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public List<TemplateSummary> getTemplates(@Context SecurityContext secCtx) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.getTemplates(actor, Optional.empty(), Optional.empty());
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
	
	@PUT
	@Path("/{name}")
	@ApiOperation(value = "Update the named template, creating it if it doesen't already exist. Returns the summarized data from the template.")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public TemplateSummary createOrReplaceTemplate(@Context SecurityContext secCtx, 
			@NotEmpty @NotNull @PathParam("name") String name,
				@NotEmpty @NotNull String data) {
		User actor = (User)secCtx.getUserPrincipal();
		return templateService.createOrReplaceTemplate(actor, name, data, Optional.empty(), Optional.empty());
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

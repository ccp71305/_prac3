package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.service.ValueAddedServiceClientService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Value Added Service API")
public class ValueAddedServiceResource {
    private final ValueAddedServiceClientService valueAddedServiceClientService;

    @Inject
    public ValueAddedServiceResource(ValueAddedServiceClientService valueAddedServiceClientService) {
        this.valueAddedServiceClientService = valueAddedServiceClientService;
    }

    //TODO: may need to refactor based on other carrier requirements
    @POST
    @Timed
    @ApiOperation(value = "Retrieve Value Added Services offered by enrolled carriers. ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/search")
    public List<ValueAddedServiceResponse> searchValueAddedService(@Context SecurityContext sc,
                                                                   @ApiParam(name = "valueAddedServiceRequest", value = "Search parameters for Value Added Services", required = true) @NotNull ValueAddedServiceRequest valueAddedServiceRequest) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
    }

    @GET
    @Timed
    @ApiOperation(value = "Retrieve archived Value Added Service Responses.")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/{id}")
    public List<ValueAddedServiceResponse> getValueAddedService(@Context SecurityContext sc,
                                                                @ApiParam(name = "id", value = "ID of archived Value Added Service response", required = true) @PathParam("id") String id) {
        return valueAddedServiceClientService.findSavedValueAddedServiceById(id);
    }
}

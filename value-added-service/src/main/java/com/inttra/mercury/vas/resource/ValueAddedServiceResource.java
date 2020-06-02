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

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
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
    public List<ValueAddedServiceResponse> getValueAddedService(@Context SecurityContext sc,
                                                                @ApiParam(name = "valueAddedServiceRequest", value = "Search parameters for Value Added Services", required = true) ValueAddedServiceRequest valueAddedServiceRequest) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
    }

    //TODO: may need to refactor based on other carrier requirements
    @GET
    @Timed
    @ApiOperation(value = "Retrieve Value Added Services offered by enrolled carriers. ", response = ValueAddedServiceResponse.class, responseContainer = "List")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    @Path("/search")
    public List<ValueAddedServiceResponse> searcValueAddedService(@Context SecurityContext sc,
                                                                  @ApiParam(name = "valueAddedServiceRequest", value = "Search parameters for Value Added Services", required = true) @QueryParam("valueAddedServiceRequest") String valueAddedServiceRequest) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
    }
}

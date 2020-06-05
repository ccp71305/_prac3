package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBValueAddedService;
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
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Value Added Service API")
public class ValueAddedServiceResource {
    private final ValueAddedServiceClientService valueAddedServiceClientService;
    private final ValueAddedServiceDao valueAddedServiceDao;

    @Inject
    public ValueAddedServiceResource(ValueAddedServiceClientService valueAddedServiceClientService,
                                     ValueAddedServiceDao valueAddedServiceDao) {
        this.valueAddedServiceClientService = valueAddedServiceClientService;
        this.valueAddedServiceDao = valueAddedServiceDao;
    }

    //TODO: may need to refactor based on other carrier requirements
    @POST
    @Timed
    @ApiOperation(value = "Retrieve Value Added Services offered by enrolled carriers. ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/search")
    public List<ValueAddedServiceResponse> searchValueAddedService(@Context SecurityContext sc,
                                                                   @ApiParam(name = "valueAddedServiceRequest", value = "Search parameters for Value Added Services", required = true) ValueAddedServiceRequest valueAddedServiceRequest) {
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
        return valueAddedServiceDao.findById(id)
                .stream()
                .map(DynamoDBValueAddedService::getInttraResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}

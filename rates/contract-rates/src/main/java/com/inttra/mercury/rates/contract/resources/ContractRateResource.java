package com.inttra.mercury.rates.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.eclipse.jetty.http.HttpStatus;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/contract")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Contract Rates Search API")
public class ContractRateResource {
    @Inject
    public ContractRateResource() {
    }

    @GET
    @Timed
    @Path("/")
    @ApiOperation(value = "Fetch contract rates by search parameters")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "commodity", value = "Commodity keyword", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "containerSize", value = "Container size (40, 20, etc.)", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "containerType", value = "Container type", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "origin", value = "UNECE Location Code of Origin Port", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "destination", value = "UNECE Location Code of Destination Port", required = true, dataType = "string", paramType = "query")
    })
    public Response search(@Context SecurityContext sc,
                           @QueryParam("commodity") String commodity,
                           @QueryParam("containerSize") String containerSize,
                           @QueryParam("containerType") String containerType,
                           @QueryParam("origin") String originUnLoc,
                           @QueryParam("destination") String destinationUnloc) throws Exception {
        InttraPrincipal principal = (InttraPrincipal)sc.getUserPrincipal();
        Integer inttraCompanyId = principal.getCompanyId();
       return Response.status(HttpStatus.OK_200).entity("sample data").build();

    }

}

package com.inttra.mercury.rates.contract.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.contract.model.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.service.ContractRateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Slf4j
@Path("/contract")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Contract Rates Search API")
public class ContractRateResource {
    private final ContractRateService contractRateService;
    @Inject
    public ContractRateResource(ContractRateService contractRateService) {
        this.contractRateService = contractRateService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Fetch contract rates by search parameters", response = String.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    public BatchFreightCalculationList search(@Context SecurityContext sc,
                                              @ApiParam(name = "commodity", value = "Commodity keyword", required = false) @QueryParam("commodity") String commodity,
                                              @ApiParam(name = "containerSize", value = "Container size (40, 20, etc.)", required = true) @QueryParam("containerSize") String containerSize,
                                              @ApiParam(name = "containerType", value = "Container type", required = true) @QueryParam("containerType") String containerType,
                                              @ApiParam(name = "origin", value = "UNECE Location Code of Origin Port", required = true) @QueryParam("origin") String originUnLoc,
                                              @ApiParam(name = "destination", value = "UNECE Location Code of Destination Port", required = true) @QueryParam("destination") String destinationUnloc) throws Exception {
        InttraPrincipal principal = (InttraPrincipal)sc.getUserPrincipal();
        Integer inttraCompanyId = principal.getCompanyId();
        return contractRateService.getRates(inttraCompanyId, commodity, containerSize, containerType, originUnLoc, destinationUnloc);
    }

}

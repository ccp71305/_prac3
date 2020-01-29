package com.inttra.mercury.rates.contract.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.contract.model.tm.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.service.ContractRateService;
import com.inttra.mercury.rates.contract.service.ISOContainerToTmContainer;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Set;

@Slf4j
@Path("/contract")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Contract Rates Search API")
public class ContractRateResource {
    private final ContractRateService contractRateService;
    private final ISOContainerToTmContainer isoContainerToTmContainer;
    @Inject
    public ContractRateResource(ContractRateService contractRateService,
                                ISOContainerToTmContainer isoContainerToTmContainer) {
        this.contractRateService = contractRateService;
        this.isoContainerToTmContainer = isoContainerToTmContainer;
    }

    @GET
    @Timed
    @ApiOperation(value = "Search for contract rates by the given parameters", response = BatchFreightCalculationList.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    @RolesAllowed({"CONTRACT_RATES_USER"})
    public List<BatchFreightCalculationList> search(@Context SecurityContext sc,
                                                    @ApiParam(name = "commodity", value = "Commodity keyword. Keywords are space delimited. If more than one keyword is provided, only the first one will be used.", required = false) @QueryParam("commodity") String commodity,
                                                    @ApiParam(name = "containers", value = "Quantity 'x' ISO container type. Multiple containers ( qty 'x' iso type) can be sent, separated by a comma", required = true) @QueryParam("containers") String containers,
                                                    @ApiParam(name = "origin", value = "UNECE Location Code of Origin Port", required = true) @QueryParam("origin") String originUnLoc,
                                                    @ApiParam(name = "destination", value = "UNECE Location Code of Destination Port", required = true) @QueryParam("destination") String destinationUnloc) throws Exception {
        InttraPrincipal principal = (InttraPrincipal)sc.getUserPrincipal();
        Integer inttraCompanyId = principal.getCompanyId();
        if (inttraCompanyId == null) {
            log.error("INTTRA Company ID was null for principal user {}", principal.getId());
            throw new WebApplicationException("Could not find INTTRA Company ID for current user", Response.Status.NOT_FOUND);
        }
        return contractRateService.getRates(inttraCompanyId, commodity, containers, originUnLoc, destinationUnloc);
    }

    @GET
    @Timed
    @Path("/containertype")
    @ApiOperation(value = "List ISO container codes available to contract rates", response = ContainerType.class, responseContainer = "Set")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    public Set<ContainerType> listIsoContainerCodes(@Context SecurityContext sc) throws Exception {
        return isoContainerToTmContainer.getIsoContainerCodes();
    }
}

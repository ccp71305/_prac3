package com.inttra.mercury.rates.spot.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.services.SpotRatesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Path("/spot")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
public class SpotRatesResource {

    private final SpotRatesService spotRatesService;
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public SpotRatesResource(SpotRatesService spotRatesService,
                             NetworkParticipantClient networkParticipantClient) {
        this.spotRatesService = spotRatesService;
        this.networkParticipantClient = networkParticipantClient;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company(s)", response = SpotRates.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    public List<SpotRates> getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                                    @ApiParam(name = "carrierScacs", value = "Comma separated list of carrier scac codes. Leave empty for all carriers", required = false) @QueryParam("carrierScacs") String scacs,
                                                    @ApiParam(name = "originUnloc", value = "UNECE location code of Origin location", required = true) @QueryParam("originUnloc") String originUnLoc,
                                                    @ApiParam(name = "departureDate", value = "Date of departure from Origin location)", required = true) @QueryParam("departureDate") String departureDate,
                                                    @ApiParam(name = "destinationUnloc", value = "UNECE location code of Destination location", required = true) @QueryParam("destinationUnloc") String destinationUnloc,
                                                    @ApiParam(name = "containers", value = "ISO container type 'x' Quantity. Multiple containers (type 'x' qty) can be sent, seprated by a comma", required = true) @QueryParam("containers") String containers) {
        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        List<Container> containerList = splitContainers(containers);
        log.debug("containerList = {}", containerList);
        List<String> scacCodes = splitScacs(scacs);
        log.debug("scacCodes = {}", scacCodes);
        return scacCodes
                .stream()
                .map(scac -> {
                    log.debug("processing scac code  = {}", scac);
                    return spotRatesService.getSpotRateOffersByScac(actor,
                            scac,
                            departureDate,
                            containerList,
                            originUnLoc,
                            destinationUnloc);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<Container> splitContainers(String containers) {
        if (Strings.isNullOrEmpty(containers)) {
            throw new WebApplicationException("At least one Container type 'x' quantity must be provided.", Response.Status.BAD_REQUEST);
        }
        List<Container> containerList = new ArrayList<>();
        List<String> containerTypeQtyList = Lists.newArrayList(containers.split(",")) ;
        for (String containerTypeQty : containerTypeQtyList) {
            String[] parts = containerTypeQty.split("x");
            if (parts.length != 2) {
                log.error("Could not parse {} into container type and size. Skipping", containerTypeQty);
                continue;
            }
            if (!StringUtils.isNumeric(parts[1])) {
                log.error("Could not parse {} as an integer. Skipping", parts[1]);
                continue;
            }
            containerList.add(new Container(Integer.parseInt(parts[1]), parts[0]));
        }
        return containerList;
    }

    private List<String> splitScacs(String scacs) {
        if (Strings.isNullOrEmpty(scacs)) {
            return Lists.newArrayList(networkParticipantClient.getAllScacCodes());
        }
        List<String> scacList = new ArrayList<>();
        for (String scac : scacs.toUpperCase().split(",")) {
            if (networkParticipantClient.isScacCodeValid(scac)) {
                scacList.add(scac);
            } else {
                log.error("Could not find SCAC Code {}. Skipping", scac);
            }
        }
        return scacList;
    }
}

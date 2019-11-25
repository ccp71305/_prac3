package com.inttra.mercury.rates.spot.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.services.CarrierSpotRatesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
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

@Path("/spot")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
@Slf4j
public class SpotRatesResource {

    private CarrierSpotRatesService carrierSpotRatesService;
    private NetworkParticipantClient networkParticipantClient;

    @Inject
    public SpotRatesResource(CarrierSpotRatesService carrierSpotRatesService,
                             NetworkParticipantClient networkParticipantClient) {
        this.carrierSpotRatesService = carrierSpotRatesService;
        this.networkParticipantClient = networkParticipantClient;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company(s)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "carrierScacs", value = "Comma separated list of carrier scac codes. Leave empty for all carreirs", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "originUnloc", value = "UNECE location code of Origin location", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "departureDate", value = "Date of departure from Origin location)", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "destinationUnloc", value = "UNECE location code of Destination location", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "containers", value = "ISO container type 'x' Quantity. Multiple containers (type 'x' qty) can be sent, seprated by a comma", required = true, dataType = "string", paramType = "query")
    })
    public List<SpotRates> getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                              @QueryParam("carrierScacs") String scacs,
                                              @QueryParam("originUnloc") String originUnLoc,
                                              @QueryParam("departureDate") String departureDate,
                                              @QueryParam("destinationUnloc") String destinationUnloc,
                                              @QueryParam("containers") String containers) {
        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        List<Container> containerList = splitContainers(containers);
        List<String> scacCodes = splitScacs(scacs);
        return scacCodes
                .stream()
                .map(scac -> {
                    return carrierSpotRatesService.getSpotRateOffersByScac(actor,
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

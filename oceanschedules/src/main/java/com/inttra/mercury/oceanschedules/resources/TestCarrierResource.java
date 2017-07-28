package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.service.TestCarrierService;
import jersey.repackaged.com.google.common.base.Optional;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


/*
 * This class is used to send carrier data with transshipments
 * It will mimic external carrier response (after enrichment etc.)
 */
@Singleton
@Path("/testCarrier")
@Slf4j
public class TestCarrierResource {

    private final TestCarrierService testCarrierService;

    @Inject
    public TestCarrierResource(TestCarrierService testCarrierService) {
        this.testCarrierService = testCarrierService;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("originPort") String originPort,
                        @QueryParam("destinationPort") String destinationPort,
                        @QueryParam("searchDate") String searchDate,
                        @QueryParam("searchDateType") String searchDateType) {
        try {
            if ((originPort != null) && (!originPort.isEmpty()) &&
                    (destinationPort != null) && (!destinationPort.isEmpty()) &&
                    (searchDate != null) && (!searchDate.isEmpty()) &&
                    (searchDateType != null) && (!searchDateType.isEmpty())) {
                List<Schedule> schedules = testCarrierService.getSchedules(getFirstPort(originPort), getFirstPort(destinationPort), searchDate, searchDateType);
                return Response.status(Response.Status.OK).entity(schedules).build();
            } else {
                return Response.status(Response.Status.OK).entity(testCarrierService.getDefaultResult()).build();
            }
        } catch (Exception e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

    private String getFirstPort(String unlocList) {
        return unlocList.split(",",-1)[0];
    }

}

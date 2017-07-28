package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import com.inttra.mercury.oceanschedules.service.VesselDetailsService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/vesseldetails")
@Slf4j
public class VesselDetailsResource {

    private VesselDetailsService vesselDetailsService;

    @Inject
    public VesselDetailsResource(VesselDetailsService vesselDetailsService) {
        this.vesselDetailsService = vesselDetailsService;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("imoNumber") String imoNumber) {
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imoNumber);
            if (vesselDetails.isPresent()) {
                return Response.status(Response.Status.OK).entity(vesselDetails.get()).build();
            }
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}

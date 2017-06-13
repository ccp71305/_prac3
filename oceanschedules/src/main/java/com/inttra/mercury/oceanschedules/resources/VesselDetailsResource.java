package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.domain.VesselDetails;
import com.inttra.mercury.oceanschedules.service.VesselDetailsService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;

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
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("imo") String imo) {
        try {
            List<VesselDetails> result = vesselDetailsService.getVesselDetails(imo);
            return Response.status(Response.Status.OK).entity(result).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}

package com.inttra.mercury.statuseventcode.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.service.StatusEventCodeService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/statuseventcode")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class StatusEventCodeResource {

    private final StatusEventCodeService statusEventCodeService;

    @Inject
    private StatusEventCodeResource(StatusEventCodeService statusEventCodeService) {
        this.statusEventCodeService = statusEventCodeService;
    }

    @GET
    @Timed
    public List<StatusEventCode> getStatEventCodes(@QueryParam("eventCode") String eventCode,
                                                   @QueryParam("classifier") String classifier,
                                                   @QueryParam("description") String description){
        return statusEventCodeService.getStatusEventCodes(eventCode, classifier, description);
    }

    @GET
    @Path("/all")
    @Timed
    public List<StatusEventCode> getAllStatusEventCodes(){
        return statusEventCodeService.getAllStatusEventCodes();
    }
}

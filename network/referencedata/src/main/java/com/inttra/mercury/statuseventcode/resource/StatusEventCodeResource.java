package com.inttra.mercury.statuseventcode.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.service.StatusEventCodeService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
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

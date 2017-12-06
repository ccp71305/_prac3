package com.inttra.mercury.cam.readytobook;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.readytobook.model.AllocationDetails;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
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

@Path("/readytobook")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ReadyToBookResource {
    private final ReadyToBookService readyToBookService;

    @Inject
    public ReadyToBookResource(ReadyToBookService readyToBookService) {
        this.readyToBookService = readyToBookService;
    }

    @GET
    @RolesAllowed({"ALLOCATION_VIEW"})
    public List<AllocationDetails> getAllocationDetails(@Context SecurityContext securityContext,
                                                        @ValidYearAndWeek @QueryParam("from") Integer yearAndWeekFrom,
                                                        @ValidYearAndWeek @QueryParam("to") Integer yearAndWeekTo) {
        if (yearAndWeekFrom > yearAndWeekTo) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }

        final User user = (User) securityContext.getUserPrincipal();
        try {
            return readyToBookService.getAllocationDetails(user,
                    YearAndWeek.valueOf(yearAndWeekFrom), YearAndWeek.valueOf(yearAndWeekTo));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }
}

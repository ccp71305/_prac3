package com.inttra.mercury.monitoring.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.monitoring.model.ApplicationStatus;
import com.inttra.mercury.monitoring.model.ApplicationStatusExternal;
import com.inttra.mercury.monitoring.service.StatusService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.util.List;
import java.util.Objects;

@Singleton
@Path("/monitoring/status")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class StatusResource {

    private final StatusService statusService;

    @Inject
    public StatusResource(StatusService statusService) {
        this.statusService = statusService;
    }

    @Path("/current")
    @GET
    @Timed
    public List<ApplicationStatusExternal> getActiveApplicationStatus(){
        List<ApplicationStatus> activeStatuses = statusService.getApplicationStatus(null, null, true, true);
        return ApplicationStatusExternal.fromApplicationStatus(activeStatuses);
    }


    @GET
    @Timed
    @RolesAllowed({"NETWORK_USER"})
    public List<ApplicationStatus> getApplicationStatus(@Context SecurityContext securityContext,
                                                        @QueryParam("applicationName") String applicationName,
                                                        @QueryParam("status") String status,
                                                        @QueryParam("active") Boolean active,
                                                        @QueryParam("display") Boolean display) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return statusService.getApplicationStatus(applicationName, status, active, display);
    }



    @POST
    @Timed
    @RolesAllowed({"SUPER_ADMIN"})
    public ApplicationStatus addApplicationStatus(@Context SecurityContext securityContext, ApplicationStatus applicationStatus) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        validateInttraCompany(inttraPrincipal);
        validateApplicationName(applicationStatus);
        validateStatus(applicationStatus);
        return statusService.insertApplicationStatus(applicationStatus, inttraPrincipal);
    }


    @GET
    @Path("{id}")
    @Timed
    @RolesAllowed({"NETWORK_USER"})
    public ApplicationStatus getApplicationStatus(@Context SecurityContext securityContext, @PathParam("id") Integer id) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return statusService.getApplicationStatusByID(id);
    }


    @PUT
    @Path("{id}")
    @Timed
    @RolesAllowed({"SUPER_ADMIN"})
    public ApplicationStatus updateApplicationStatus(@Context SecurityContext securityContext, @PathParam("id") Integer id, ApplicationStatus applicationStatus) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        validateInttraCompany(inttraPrincipal);
        validateApplicationName(applicationStatus);
        validateStatus(applicationStatus);

        if (!Objects.equals(id, applicationStatus.getId())) {
            throw new WebApplicationException("ID in path does not match ID in ApplicationStatus object", HttpStatus.SC_BAD_REQUEST);

        }
        return statusService.updateApplicationStatus(applicationStatus, inttraPrincipal);
    }

    @DELETE
    @Path("{id}")
    @Timed
    @RolesAllowed({"SUPER_ADMIN"})
    public void deleteApplicationStatus(@Context SecurityContext securityContext, @PathParam("id") Integer id) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        validateInttraCompany(inttraPrincipal);
        ApplicationStatus applicationStatus = statusService.getApplicationStatusByID(id);
        log.info("Deleting ApplicationStatus with ID: {} ,ApplicationStatus {} ", id, applicationStatus);
        statusService.deleteApplicationStatus(id);
    }

    private void validateInttraCompany(InttraPrincipal inttraPrincipal) {

        if (inttraPrincipal.getCompanyId() != 1000) {
            throw new WebApplicationException(HttpStatus.SC_UNAUTHORIZED);
        }
    }

    private void validateApplicationName(ApplicationStatus applicationStatus) {
        if (StringUtils.isBlank(applicationStatus.getApplicationName())) {
            throw new WebApplicationException("ApplicationName cannot be empty.", HttpStatus.SC_BAD_REQUEST);
        }

        List<ApplicationStatus> list = statusService.getAllApplicationStatus();
        boolean exist = list.stream()
                            .anyMatch(s -> applicationStatus.getApplicationName().trim().equalsIgnoreCase(s.getApplicationName())
                                    && !Objects.equals(applicationStatus.getId(), s.getId()));

        if (exist) {
            throw new WebApplicationException("ApplicationName " + applicationStatus.getApplicationName().trim() +  " already exists.", HttpStatus.SC_BAD_REQUEST);
        }
    }

    private void validateStatus(ApplicationStatus applicationStatus) {
        if (StringUtils.isBlank(applicationStatus.getStatus())) {
            throw new WebApplicationException("Application status cannot be empty.", HttpStatus.SC_BAD_REQUEST);
        }
    }
}
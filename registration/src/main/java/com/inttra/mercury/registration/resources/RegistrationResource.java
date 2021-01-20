package com.inttra.mercury.registration.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationFetchType;
import com.inttra.mercury.registration.services.RegistrationService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Singleton
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class RegistrationResource {

    private RegistrationService registrationService;

    @Inject
    public RegistrationResource(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }


    @POST
    @Timed
    @Path("register")
    @RolesAllowed({"REGISTRATION_EXTERNAL_CLIENT", "REGISTRATION_ADMIN"})
    public RegistrationDetail register(@Context SecurityContext secContxt, @NotNull @Valid RegistrationDetail registrationDetail) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) secContxt.getUserPrincipal();
        return registrationService.register(inttraPrincipal, registrationDetail);
    }

    @POST
    @Timed
    @Path("assign")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail assignUser(@Context SecurityContext context, @NotNull @Valid AssignUserRequest assignUserRequest) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.assignUser(inttraPrincipal, assignUserRequest);
    }


    @GET
    @Timed
    @Path("{registrationId}")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail getRegistration(@Context SecurityContext context, @Valid @NotEmpty @PathParam("registrationId") String registrationId) {
        return registrationService.getRegistrationDetailForId(registrationId);
    }

    @GET
    @Timed
    @Path("/fetch/{registrationfetchtype}")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public List<RegistrationDetail> fetchRegistrations(@Context SecurityContext context, @Valid @NotEmpty @PathParam("registrationfetchtype") String registrationfetchtype) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        RegistrationFetchType fetchType = RegistrationFetchType.fromString(registrationfetchtype);

        switch (fetchType) {
            case ALL:
                return registrationService.getAllRegistrationRecords();

            case OPEN:
                return registrationService.getAllOpenedRegistrationRecords();

            case ASSIGNED:
                return registrationService.getAllAssignedToUserRegistrationRecords(inttraPrincipal.getId());

            case UNASSIGNED:
                return registrationService.getAllUnassignedRegistrationRecords();

            case TERMINAL:
                return registrationService.getAllRegistrationStatusWithTerminalStatus();

                default:
                    throw new IllegalArgumentException("Unknown fetch type");
        }
    }
}

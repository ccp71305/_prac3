package com.inttra.mercury.registration.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationFetchType;
import com.inttra.mercury.registration.services.RegistrationService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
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
        return registrationService.get(registrationId);
    }

    @GET
    @Timed
    @Path("fetch/{registrationfetchtype}")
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

    @POST
    @Timed
    @Path("process/assigninttracompanyId")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail assignInttraCompanyId(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                                    @Valid @NotNull @QueryParam("versionNumber") Integer versionNumber) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, registrationId, versionNumber);
    }

    @POST
    @Timed
    @Path("process/docompliance")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail doCompliance(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                           @Valid @NotNull @QueryParam("versionNumber") Integer versionNumber) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.doComplianceCheck(inttraPrincipal, registrationId, versionNumber);
    }

    @POST
    @Timed
    @Path("process/approve")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail approve(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                            @Valid @NotNull @QueryParam("versionNumber") Integer versionNumber) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.approve(inttraPrincipal, registrationId, versionNumber);
    }


    @POST
    @Timed
    @Path("process/update")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail updateRegistration(@Context SecurityContext context,
                                                 RegistrationDetail registrationDetailToUpdate,
                                                 @QueryParam("triggerofac") boolean triggerOfacCheck) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.update(inttraPrincipal, registrationDetailToUpdate, triggerOfacCheck);
    }

    @POST
    @Timed
    @Path("process/decline/{emailType}")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail declineRegistration(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                            @Valid @NotNull @QueryParam("versionNumber") Integer versionNumber,
                                            @Valid @NotNull @PathParam("emailType") String emailType) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        EmailType emailTypeValue =  EmailType.fromString(emailType);
        return registrationService.declineRegistration(inttraPrincipal, registrationId, versionNumber, emailTypeValue);
    }

    @POST
    @Timed
    @Path("process/onhold")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail holdRegistration(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                                  @Valid @NotNull @QueryParam("versionNumber") Integer versionNumber) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return registrationService.holdRegistration(inttraPrincipal, registrationId, versionNumber);
    }


    @POST
    @Timed
    @Path("process/sendemail/{emailType}")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public RegistrationDetail sendEmail(@Context SecurityContext context, @Valid @NotEmpty @QueryParam("registrationId") String registrationId,
                                        @Valid @NotNull @QueryParam("versionNumber") Integer versionNumbr,
                                        @Valid @NotNull @PathParam("emailType") String emailType) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        EmailType emailTypeValue =  EmailType.fromString(emailType);

        switch (emailTypeValue) {
            case WLC:
                return registrationService.sendWelcomeEmail(inttraPrincipal, registrationId, versionNumbr);

            case ONH:
                return registrationService.sendHoldEmail(inttraPrincipal, registrationId, versionNumbr);

            case DDA:
            case DNR:
            case DUA:
                return registrationService.sendDeclinedEmail(inttraPrincipal, registrationId, versionNumbr, emailTypeValue);

            case APR:
                return registrationService.sendApprovedEmail(inttraPrincipal, registrationId, versionNumbr);

            default:
                throw new IllegalArgumentException("Invalid email type");
        }
    }


    @GET
    @Timed
    @Path("export")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public List<RegistrationDetail> export() {
        return registrationService.exportRegistrations();
    }

    @DELETE
    @Timed
    @Path("delete/{registrationId}")
    @RolesAllowed({"REGISTRATION_ADMIN"})
    public void deleteRegistration(@Valid @NotEmpty @PathParam("registrationId") String registrationId) {
        registrationService.deleteRegistration(registrationId);
    }


}

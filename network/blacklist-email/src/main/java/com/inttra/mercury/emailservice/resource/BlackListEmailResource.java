package com.inttra.mercury.emailservice.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.emailservice.model.BlackListEmail;
import com.inttra.mercury.emailservice.model.BlackListEmailLite;
import com.inttra.mercury.emailservice.service.BlackListEmailService;
import java.util.List;
import java.util.Optional;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.extern.java.Log;
import org.hibernate.validator.constraints.NotEmpty;

@Singleton
@Path("/blacklistemail")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class BlackListEmailResource {

    private BlackListEmailService blackListEmailService;

    @Inject
    public BlackListEmailResource(BlackListEmailService blackListEmailService) {
        this.blackListEmailService = blackListEmailService;
    }

    @PUT
    @Timed
    @Path("/add")
    public BlackListEmail addToBlackListEmail(@Valid BlackListEmail blackListEmail) {
        if (!blackListEmailService.isValidRequest(blackListEmail)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return blackListEmailService.AddOrUpdateToBlackListEmails(blackListEmail);

    }

    @PUT
    @Timed
    @Path("/update")
    public BlackListEmail updateToBlackListEmail(@Valid BlackListEmail blackListEmail) {
        if (!blackListEmailService.isValidRequest(blackListEmail)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return blackListEmailService.AddOrUpdateToBlackListEmails(blackListEmail);
    }

    @PUT
    @Timed
    @Path("/delete/{emailAddress}")
    public void deleteFromBlackList(@Valid @PathParam("emailAddress") @NotNull @NotEmpty String emailAddress) {
        blackListEmailService.deleteFromBlackListEmails(emailAddress);
    }

    @GET
    @Timed
    @Path("/lite/{emailAddress}")
    public Optional<BlackListEmailLite> getBlackListEmail(@PathParam("emailAddress") @NotNull @NotEmpty String emailAddress) {
        return blackListEmailService.getBlackListEmail(emailAddress);
    }

    @GET
    @Timed
    @Path("/lite")
    public List<BlackListEmailLite> getFilteredBlackListEmails(@QueryParam("emailAddress") @NotNull @NotEmpty List<String> emailAddressList) {
        return blackListEmailService.getFilteredBlackListEmails(emailAddressList);
    }

    @GET
    @Timed
    @Path("/lite/all")
    public List<BlackListEmailLite> getAllBlackListEmails() {
        return blackListEmailService.getAllBlackListEmails();
    }

    @GET
    @Timed
    @Path("/details/{emailAddress}")
    public Optional<BlackListEmail> getBlackListEmailDetails(@PathParam("emailAddress")@NotNull @NotEmpty String emailAddress) {
        return blackListEmailService.getBlackListEmailDetails(emailAddress);
    }

}

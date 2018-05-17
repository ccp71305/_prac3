package com.inttra.mercury.emailservice.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.service.BlacklistEmailService;
import java.util.List;
import java.util.Optional;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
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
@Path("/blacklist-email")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class BlacklistEmailResource {

    private BlacklistEmailService blacklistEmailService;

    @Inject
    public BlacklistEmailResource(BlacklistEmailService blacklistEmailService) {
        this.blacklistEmailService = blacklistEmailService;
    }

    @POST
    @Timed
    @Path("/add")
    public BlacklistEmail addToBlackListEmail(@Valid BlacklistEmail blacklistEmail) {
        if (!blacklistEmailService.isValidRequest(blacklistEmail)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return blacklistEmailService.addOrUpdateToBlackListEmails(blacklistEmail);

    }

    @POST
    @Timed
    @Path("/delete")
    public void deleteFromBlackList(@Valid @NotNull @NotEmpty String emailAddress) {
        blacklistEmailService.deleteFromBlackListEmails(emailAddress);
    }

    @POST
    @Timed
    @Path("/validate")
    public List<String> filterBlacklistedEmails(@NotNull @NotEmpty List<String> emailAddressList) {
        return blacklistEmailService.filterBlacklistedEmails(emailAddressList);
    }
}

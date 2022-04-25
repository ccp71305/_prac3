package com.inttra.mercury.emailservice.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.service.BlacklistEmailService;
import java.util.List;
import java.util.Optional;
import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import lombok.extern.java.Log;
import org.hibernate.validator.constraints.NotEmpty;

@Singleton
@Path("/blacklist-email")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
// This resource uses Posts for all URIs to avoid passing sensitive emails in the clear.
public class BlacklistEmailResource {

    private BlacklistEmailService blacklistEmailService;

    @Inject
    public BlacklistEmailResource(BlacklistEmailService blacklistEmailService) {
        this.blacklistEmailService = blacklistEmailService;
    }

    @POST
    @Timed
    @Path("/add")
    public BlacklistEmail addToBlackListEmail(@Context SecurityContext context,@Valid BlacklistEmail blacklistEmail) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        log.info("Fetch all initiated by user:"+ inttraPrincipal.getId());
        if (!blacklistEmailService.isValidRequest(blacklistEmail)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return blacklistEmailService.addOrUpdateToBlackListEmails(blacklistEmail,inttraPrincipal);

    }

    @DELETE
    @Timed
    @Path("/delete")
    @RolesAllowed("NETWORK_ADMIN")
    public boolean deleteFromBlackList(@Context SecurityContext context, @Valid @NotNull @NotEmpty String emailAddress){
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        log.info("Blacklist Email delete initiated by user:"+ inttraPrincipal.getId());
        try {
            blacklistEmailService.deleteFromBlackListEmails(emailAddress);
            return true;
        }
        catch (DBRecordNotFoundException  ex){
            throw new NotFoundException(String.format("EmailAddress not found in db %s",emailAddress));
        }
    }

    @POST
    @Timed
    @Path("/validate")
    public List<String> filterBlacklistedEmails(@NotNull @NotEmpty List<String> emailAddressList) {
        return blacklistEmailService.filterBlacklistedEmails(emailAddressList);
    }

    @POST
    @Timed
    @Path("/all")
    @RolesAllowed("NETWORK_ADMIN")
    public List<BlacklistEmail> fetchAll(@Context SecurityContext context, @QueryParam("limit") Integer limit, String exclusiveStartKey) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        log.info("Blacklist Email fetch all initiated by user:"+ inttraPrincipal.getId());
        return blacklistEmailService.fetchAll(limit, exclusiveStartKey);
    }

    @POST
    @Timed
    @Path("/find")
    public BlacklistEmail find(@Context SecurityContext context, @NotNull @NotEmpty String emailAddress) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        log.info("BlackList Email find initiated by user:"+ inttraPrincipal.getId());
        Optional<BlacklistEmail> blacklistEmail = blacklistEmailService.find(emailAddress);
        return blacklistEmail.orElseThrow(() -> new NotFoundException(emailAddress));
    }
}

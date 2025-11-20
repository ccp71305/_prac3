package com.inttra.mercury.emailservice.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.service.BlacklistEmailService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.java.Log;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;
import java.util.Optional;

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

    /**
     * Deletes an email address from the blacklist.
     *
     * @param context the security context
     * @param emailAddress the email address to delete
     * @return true if the deletion was successful
     * @throws WebApplicationException with 404 status if the email address is not found
     */
    @DELETE
    @Timed
    @Path("/delete")
    @RolesAllowed("NETWORK_ADMIN")
    public boolean deleteFromBlackList(@Context SecurityContext context, @Valid @NotNull @NotEmpty String emailAddress){
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        log.info("Blacklist Email delete initiated by user:"+ inttraPrincipal.getId());
        blacklistEmailService.deleteFromBlackListEmails(emailAddress);
        return true;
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

package com.inttra.mercury.sso.oauth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Singleton
@Path("/oauth/metadata")
@Produces({MediaType.APPLICATION_JSON})
@Slf4j
public class OAuthMetadataResource {

    private OAuthMetadataService oAuthMetadataService;

    @Inject
    public OAuthMetadataResource(OAuthMetadataService oAuthMetadataService) {
        this.oAuthMetadataService = oAuthMetadataService;
    }

    @POST
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/{metadataType}")
    public OAuthMetadata createOrUpdate(@Context SecurityContext securityContext, @Valid @NotNull String metadata, @Valid @NotNull @PathParam("metadataType") String metadataType) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.createOrUpdate(loggedInUser, metadata, metadataType);
    }

    @GET
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/{metadataType}/{id}")
    public OAuthMetadata getMetadata(@NotNull @PathParam("id") String id, @NotNull @PathParam("metadataType") String metadataType) {
        return oAuthMetadataService.get(id, metadataType);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/add/referrer/{override}")
    public OAuthMetadata addReferrerHosts(@Context SecurityContext securityContext, @Valid @NotNull ReferrerRequest referrerRequest, @PathParam("override") boolean override) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.addReferrer(loggedInUser, referrerRequest, override);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/enable/{metadataType}/{id}")
    public OAuthMetadata enableMetadata(@Context SecurityContext securityContext , @NotNull @PathParam("id") String id, @NotNull @PathParam("metadataType") String metadataType) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.updateStatus(loggedInUser, id, metadataType, true);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/disable/{metadataType}/{id}")
    public OAuthMetadata disableMetadata(@Context SecurityContext securityContext ,@NotNull @PathParam("id") String id, @NotNull @PathParam("metadataType") String metadataType) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.updateStatus(loggedInUser, id, metadataType, false);
    }

    @GET
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/all")
    public List<OAuthMetadata> fetchAllMetadata() {
        return oAuthMetadataService.fetchAll();
    }


    @GET
    @Timed
    @Path("/isOAuthhost")
    public boolean isSamlHost(@Valid @NotNull @QueryParam("hosturl") String hostUrl) {
        return oAuthMetadataService.isOAuthHost(hostUrl);
    }
}

package com.inttra.mercury.sso.oauth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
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
import java.util.Base64;
import java.util.List;

@Singleton
@Path("/oauth/metadata")
@Produces({MediaType.APPLICATION_JSON})
@Slf4j
public class OAuthMetadataResource {

    private OAuthMetadataService oAuthMetadataService;
    private Base64.Decoder base64decoder;

    @Inject
    public OAuthMetadataResource(OAuthMetadataService oAuthMetadataService) {
        this.oAuthMetadataService = oAuthMetadataService;
        this.base64decoder = Base64.getDecoder();
    }

    @POST
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/static/{metadataType}")
    public OAuthMetadata createOrUpdateStaticMetadata(@Context SecurityContext securityContext, @Valid @NotNull String metadata, @Valid @NotNull @PathParam("metadataType") String metadataType) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.createOrUpdateStaticMetadata(loggedInUser, metadata, metadataType);
    }

    @POST
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/dynamic")
    public OAuthMetadata createOrUpdateDynamicMetadata(@Context SecurityContext securityContext, @Valid @NotEmpty String issuerPayload) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(loggedInUser, issuerPayload);
    }

    @GET
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/{metadataType}/{id}")
    public OAuthMetadata getMetadata(@NotNull @PathParam("id") String id, @NotNull @PathParam("metadataType") String metadataType, @QueryParam("idEncoded") boolean idEncoded) {
        String requestId = idEncoded ? new String(base64decoder.decode(id)) : id;
        return oAuthMetadataService.get(requestId, metadataType);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/referrer/{override}")
    public OAuthMetadata addReferrerHosts(@Context SecurityContext securityContext, @Valid @NotNull ReferrerRequest referrerRequest, @PathParam("override") boolean override) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.addReferrer(loggedInUser, referrerRequest, override);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/enable/{metadataType}/{id}")
    public OAuthMetadata enableMetadata(@Context SecurityContext securityContext ,
                                        @NotNull @PathParam("id") String id,
                                        @NotNull @PathParam("metadataType") String metadataType,
                                        @QueryParam("idEncoded") boolean idEncoded) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        String requestId = idEncoded ? new String(base64decoder.decode(id)) : id;
        return oAuthMetadataService.updateStatus(loggedInUser, requestId, metadataType, true);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/disable/{metadataType}/{id}")
    public OAuthMetadata disableMetadata(@Context SecurityContext securityContext ,
                                         @NotNull @PathParam("id") String id,
                                         @NotNull @PathParam("metadataType") String metadataType,
                                         @QueryParam("idEncoded") boolean idEncoded) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        String requestId = idEncoded ? new String(base64decoder.decode(id)) : id;
        return oAuthMetadataService.updateStatus(loggedInUser, requestId, metadataType, false);
    }

    @GET
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/all")
    public List<OAuthMetadata> fetchAllMetadata() {
        return oAuthMetadataService.fetchAll();
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/clientinfo/{metadataType}/{id}")
    public OAuthMetadata addClientInfo(@Context SecurityContext securityContext,
                                       @NotNull @PathParam("id") String id,
                                       @NotNull @PathParam("metadataType") String metadataType,
                                       @Valid @NotNull OAuthClientInfo clientInfo,
                                       @QueryParam("idEncoded") boolean idEncoded) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        String requestId = idEncoded ? new String(base64decoder.decode(id)) : id;
        return oAuthMetadataService.addClientInfo(loggedInUser, clientInfo, requestId, metadataType);
    }

    @GET
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/clientinfo/{metadataType}/{id}")
    public OAuthClientInfo getClientInfo(@Context SecurityContext securityContext,
                                         @NotNull @PathParam("id") String id,
                                         @NotNull @PathParam("metadataType") String metadataType,
                                         @QueryParam("idEncoded") boolean idEncoded  ) {
        String requestId = idEncoded ? new String(base64decoder.decode(id)) : id;
        return oAuthMetadataService.getClientInfo(requestId, metadataType);
    }


    @GET
    @Timed
    @Path("/isOAuthhost")
    public boolean isSamlHost(@Valid @NotNull @QueryParam("hosturl") String hostUrl) {
        return oAuthMetadataService.isOAuthHost(hostUrl);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/add/provider")
    public OAuthMetadata addOrUpdateAuthenticationProviderName(@Context SecurityContext securityContext, @Valid @NotNull ProviderUpdateRequest providerUpdateRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return oAuthMetadataService.addOrUpdateAuthenticationProviderName(loggedInUser, providerUpdateRequest);
    }

    @GET
    @Timed
    @Path("/authenticationprovidernames")
    public List<String> fetchAllAuthenticationProviderNames() {
        return oAuthMetadataService.fetchAllAuthenticationProviderNames();
    }
}

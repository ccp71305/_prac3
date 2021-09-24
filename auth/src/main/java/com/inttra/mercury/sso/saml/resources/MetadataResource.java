package com.inttra.mercury.sso.saml.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.saml.model.ReferrerRequest;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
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
@Path("/saml/metadata")
@Produces({
        MediaType.APPLICATION_JSON,
        MediaType.APPLICATION_XML
})
@Slf4j
public class MetadataResource {

    private MetadataService metadataService;

    @Inject
    public MetadataResource(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @POST
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/{entityDescriptorType}")
    public SAMLMetadata createOrUpdateIDPMetadata(@Context SecurityContext securityContext, @Valid @NotNull String metadataXml,
                                                  @Valid @PathParam("entityDescriptorType") EntityDescriptorType entityDescriptorType) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return metadataService.createOrUpdate(loggedInUser, metadataXml, entityDescriptorType);
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/{entityId}")
    public SAMLMetadata getMetadata(@NotNull @PathParam("entityId") String entityId) {
        return metadataService.get(entityId);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/add/referrer/{override}")
    public SAMLMetadata addReferrerEntityMap(@Context SecurityContext securityContext, @Valid @NotNull ReferrerRequest referrerRequest, @PathParam("override") boolean override) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return metadataService.addReferrer(loggedInUser, referrerRequest, override);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/enable/{entityId}")
    public SAMLMetadata enableMetadata(@Context SecurityContext securityContext ,@NotNull @PathParam("entityId") String entityId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return metadataService.updateStatus(loggedInUser, entityId, true);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/disable/{entityId}")
    public SAMLMetadata disableMetadata(@Context SecurityContext securityContext ,@NotNull @PathParam("entityId") String entityId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return metadataService.updateStatus(loggedInUser, entityId, false);
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/all")
    public List<SAMLMetadata> fetchAllMetadata() {
        return metadataService.fetchAll();
    }


    @GET
    @Timed
    @Path("/issamlhost")
    public boolean isSamlHost(@Valid @NotNull @QueryParam("hosturl") String hostUrl) {
        return metadataService.isSamlHost(hostUrl);
    }

    @POST
    @Timed
    @RolesAllowed({"SSO_ADMIN"})
    @Path("/add/provider")
    public SAMLMetadata addOrUpdateProviderName(@Context SecurityContext securityContext, @Valid @NotNull ProviderUpdateRequest providerUpdateRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return metadataService.addOrUpdateProviderName(loggedInUser, providerUpdateRequest);
    }

    @GET
    @Timed
    @Path("/idpprovidernames")
    public List<String> fetchAllExternalIDPProviderNames() {
        return metadataService.fetchAllExternalIDPProviderNames();
    }
}

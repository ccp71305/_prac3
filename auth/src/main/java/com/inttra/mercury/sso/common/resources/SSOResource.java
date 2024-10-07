package com.inttra.mercury.sso.common.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.services.SSOService;
import com.inttra.mercury.sso.common.services.UrlMappingMaintenanceService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.http.HttpServletResponse;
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
import lombok.extern.slf4j.Slf4j;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;

@Singleton
@Path("/sso")
@Produces({
        MediaType.TEXT_HTML,
        MediaType.APPLICATION_XML,
        MediaType.APPLICATION_JSON,
        MediaType.TEXT_PLAIN
})
@Slf4j
public class SSOResource {
    private SSOService ssoService;
    private UrlMappingMaintenanceService urlMappingMaintenanceService;

    @Inject
    public SSOResource(SSOService ssoService,UrlMappingMaintenanceService urlMappingMaintenanceService) {
        this.ssoService = ssoService;
        this.urlMappingMaintenanceService = urlMappingMaintenanceService;
    }


    @GET
    @Timed
    @Path("/mappedurl")
    @Produces({MediaType.TEXT_PLAIN})
    public String getMappedUrl(@QueryParam("destinationParams") String destinationParamsBas64Encoded) {
        return ssoService.getMappedUrl(destinationParamsBas64Encoded);
    }

    @GET
    @Timed
    @Path("/usersession")
    public void getUserSession(@Context HttpServletResponse httpServletResponse,
                                 @QueryParam("refererHost") @NotNull String refererHostBase64Encoded,
                                 @QueryParam("destinationParams") @NotNull String destinationParamsBase64Encoded) {
        log.info("SSOResource:getUserSession refererHostBase64Encoded {}  destinationParamsBase64Encoded {}",refererHostBase64Encoded,destinationParamsBase64Encoded);
        ssoService.getUserSession(httpServletResponse, refererHostBase64Encoded, destinationParamsBase64Encoded);
    }

    @GET
    @Timed
    @Path("/urlmapping")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<UrlDetail> getUrlMapping(@QueryParam("id") Integer id,
                                         @QueryParam("component") String component) {
        if((id == null && Strings.isNullOrEmpty(component)) || (id != null && !Strings.isNullOrEmpty(component))) {
            throw new IllegalArgumentException("Provide either 'id' or 'component' parameter");
        }
        return (id != null) ?  Collections.singletonList(urlMappingMaintenanceService.getUrlMappingById(id)) :
                urlMappingMaintenanceService.getUrlMappingByComponent(component);
    }

    @POST
    @Timed
    @Path("/urlmapping")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UrlDetail upsertUrlMapping(@Context SecurityContext context, @Valid @NotNull UrlDetail urlDetail) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal)  context.getUserPrincipal();
        if(urlDetail.getId() == null) {
            return urlMappingMaintenanceService.addUrlMapping(inttraPrincipal, urlDetail);
        } else {
            return urlMappingMaintenanceService.updateUrlMapping(inttraPrincipal, urlDetail);
        }
    }

    @DELETE
    @Timed
    @Path("/urlmapping/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteUrlMapping(@PathParam("id") Integer id) {
        urlMappingMaintenanceService.deleteUrlMapping(id);
    }

    @GET
    @Timed
    @Path("/authproviders")
    public List<String> getAuthProviderName() {
        return ssoService.getAuthProviderNames();
    }
}

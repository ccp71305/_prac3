package com.inttra.mercury.sso.common.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.services.SSOService;
import com.inttra.mercury.sso.common.services.UrlMappingMaintenanceService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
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

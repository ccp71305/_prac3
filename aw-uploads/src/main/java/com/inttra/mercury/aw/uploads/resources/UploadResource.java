package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.aw.uploads.application.UploadFileCommand;
import com.inttra.mercury.aw.uploads.application.UploadJsonCommand;
import com.inttra.mercury.aw.uploads.application.UploadResponse;
import com.inttra.mercury.aw.uploads.application.UploadService;
import com.inttra.mercury.aw.uploads.infrastructure.authorization.AuthorizationService;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContextFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.InputStream;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Upload API")
public final class UploadResource {
    private final UploadService uploadService;
    private final AuthorizationService authorizationService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public UploadResource(
            UploadService uploadService,
            AuthorizationService authorizationService,
            TenantContextFactory tenantContextFactory) {
        this.uploadService = uploadService;
        this.authorizationService = authorizationService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{application}/{type}/json")
    @Timed
    public UploadResponse uploadJson(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @NotBlank @HeaderParam("fileName") String fileName,
            @NotBlank String content) {
        try {
            if (!authorizationService.isAuthorized(securityContext, application, type)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return uploadService.uploadJson(
                    new UploadJsonCommand(application, type, fileName, content, tenantContext));
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Path("/{application}/{type}/file")
    @Timed
    public UploadResponse uploadFile(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @NotBlank @HeaderParam("fileName") String fileName,
            @NotNull @FormDataParam("file") InputStream content) {
        try {
            if (!authorizationService.isAuthorized(securityContext, application, type)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return uploadService.uploadFile(
                    new UploadFileCommand(application, type, fileName, content, tenantContext));
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }
}

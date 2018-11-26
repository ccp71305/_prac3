package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.aw.uploads.application.UploadFileCommand;
import com.inttra.mercury.aw.uploads.application.UploadJsonCommand;
import com.inttra.mercury.aw.uploads.application.UploadResponse;
import com.inttra.mercury.aw.uploads.application.UploadService;
import com.inttra.mercury.aw.uploads.infrastructure.authorization.AuthorizationService;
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

    @Inject
    public UploadResource(UploadService uploadService, AuthorizationService authorizationService) {
        this.uploadService = uploadService;
        this.authorizationService = authorizationService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{application}/{type}/json")
    @Timed
    public Response uploadJson(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @NotBlank @HeaderParam("fileName") String fileName,
            @NotBlank String content) {
        if (!authorizationService.isAuthorized(securityContext, application, type)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        InttraPrincipal userPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        UploadResponse uploadResponse = uploadService.uploadJson(
                new UploadJsonCommand(userPrincipal.getCompanyId(), application, type, fileName, content));
        return Response.ok(uploadResponse).build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Path("/{application}/{type}/file")
    @Timed
    public Response uploadFile(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @NotBlank @HeaderParam("fileName") String fileName,
            @NotNull @FormDataParam("file") InputStream content) {
        if (!authorizationService.isAuthorized(securityContext, application, type)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        InttraPrincipal userPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        UploadResponse uploadResponse = uploadService.uploadFile(
                new UploadFileCommand(userPrincipal.getCompanyId(), application, type, fileName, content));
        return Response.ok(uploadResponse).build();
    }
}

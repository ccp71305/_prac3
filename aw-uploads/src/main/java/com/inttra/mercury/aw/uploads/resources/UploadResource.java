package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.aw.uploads.application.upload.UploadFileCommand;
import com.inttra.mercury.aw.uploads.application.upload.UploadJsonCommand;
import com.inttra.mercury.aw.uploads.application.upload.UploadResponse;
import com.inttra.mercury.aw.uploads.application.upload.UploadService;
import com.inttra.mercury.aw.uploads.infrastructure.authorization.AuthorizationService;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContextFactory;
import com.inttra.mercury.aw.uploads.infrastructure.utils.JsonValidator;
import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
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
    private final JsonValidator jsonValidator;

    @Inject
    public UploadResource(
            UploadService uploadService,
            AuthorizationService authorizationService,
            TenantContextFactory tenantContextFactory,
            JsonValidator jsonValidator) {
        this.uploadService = uploadService;
        this.authorizationService = authorizationService;
        this.tenantContextFactory = tenantContextFactory;
        this.jsonValidator = jsonValidator;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{application}/{type}/json")
    @Timed
    public UploadResponse uploadJson(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @NotBlank @QueryParam("fileName") String fileName,
            @NotBlank String content) {
        try {
            if (!authorizationService.isAuthorized(securityContext, application, type)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }

            if (!jsonValidator.isValidJson(content)) {
                throw new WebApplicationException("Body is no valid json.", Response.Status.BAD_REQUEST);
            }

            Result<TenantContext> tenantContextOrError = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (tenantContextOrError.isFailure()) {
                throw new WebApplicationException(tenantContextOrError.getErrorString(), Response.Status.BAD_REQUEST);
            }

            return uploadService.uploadJson(
                    new UploadJsonCommand(application, type, fileName, content, tenantContextOrError.get()));
        } catch (Exception ex) {
            log.error("uploadJson", ex);
            throw ex;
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
            @NotBlank @QueryParam("fileName") String fileName,
            @NotNull @FormDataParam("file") InputStream content) {
        try {
            if (!authorizationService.isAuthorized(securityContext, application, type)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }

            Result<TenantContext> tenantContextOrError = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (tenantContextOrError.isFailure()) {
                throw new WebApplicationException(tenantContextOrError.getErrorString(), Response.Status.BAD_REQUEST);
            }

            return uploadService.uploadFile(
                    new UploadFileCommand(application, type, fileName, content, tenantContextOrError.get()));
        } catch (Exception ex) {
            log.error("uploadFile", ex);
            throw ex;
        }
    }
}

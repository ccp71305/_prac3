package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.aw.uploads.application.status.SearchResponse;
import com.inttra.mercury.aw.uploads.application.status.StatusService;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContextFactory;
import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Optional;

@Path("/status")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Upload Status API")
public class StatusResource {
    private final StatusService statusService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public StatusResource(
            StatusService statusService,
            TenantContextFactory tenantContextFactory) {
        this.statusService = statusService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @GET
    @Path("/{id}")
    @Timed
    public Optional<UploadStatus> statusById(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("id") String id) {
        try {
            Result<TenantContext> tenantContextOrError = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (tenantContextOrError.isFailure()) {
                throw new WebApplicationException(tenantContextOrError.getErrorString(), Response.Status.BAD_REQUEST);
            }
            return statusService.statusById(id, tenantContextOrError.get());
        } catch (Exception ex) {
            log.error("statusById", ex);
            throw ex;
        }
    }

    @GET
    @Path("/search/{application}")
    @Timed
    public SearchResponse statusByApplication(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @QueryParam("size") Integer pageSize,
            @QueryParam("cursor") String pageCursor) {
        try {
            if (pageCursor != null && pageSize == null) {
                throw new WebApplicationException("Page size has to be specified when using pagination", Response.Status.BAD_REQUEST);
            }

            Result<TenantContext> tenantContextOrError = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (tenantContextOrError.isFailure()) {
                throw new WebApplicationException(tenantContextOrError.getErrorString(), Response.Status.BAD_REQUEST);
            }

            return statusService.statusByApplication(
                    application, tenantContextOrError.get(), Optional.ofNullable(pageSize), Optional.ofNullable(pageCursor));
        } catch (Exception ex) {
            log.error("statusByApplication", ex);
            throw ex;
        }
    }

    @GET
    @Path("/search/{application}/{type}")
    @Timed
    public SearchResponse statusByApplicationAndType(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type,
            @QueryParam("size") @DefaultValue("10") Integer pageSize,
            @QueryParam("cursor") String pageCursor) {
        try {
            if (pageCursor != null && pageSize == null) {
                throw new WebApplicationException("Page size has to be specified when using pagination", Response.Status.BAD_REQUEST);
            }

            Result<TenantContext> tenantContextOrError = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (tenantContextOrError.isFailure()) {
                throw new WebApplicationException(tenantContextOrError.getErrorString(), Response.Status.BAD_REQUEST);
            }

            return statusService.statusByApplicationAndType(
                    application, type, tenantContextOrError.get(), Optional.ofNullable(pageSize), Optional.ofNullable(pageCursor));
        } catch (Exception ex) {
            log.error("statusByApplicationAndType", ex);
            throw ex;
        }
    }
}

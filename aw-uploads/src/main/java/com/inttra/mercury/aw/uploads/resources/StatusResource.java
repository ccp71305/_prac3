package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContextFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/status")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Upload Status API")
public class StatusResource {
    private final UploadStatusRepository uploadStatusRepository;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public StatusResource(UploadStatusRepository uploadStatusRepository, TenantContextFactory tenantContextFactory) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.tenantContextFactory = tenantContextFactory;
    }

    @GET
    @Path("/{id}")
    @Timed
    public Optional<UploadStatus> statusById(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("id") String id) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return uploadStatusRepository.getById(id, tenantContext);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/search/{application}")
    @Timed
    public List<UploadStatus> statusByApplication(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return uploadStatusRepository.getByApplication(application, tenantContext);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/search/{application}/{type}")
    @Timed
    public List<UploadStatus> statusByApplicationAndType(
            @NotNull @Context SecurityContext securityContext,
            @NotBlank @PathParam("application") String application,
            @NotBlank @PathParam("type") String type) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return uploadStatusRepository.getByApplicationAndType(application, type, tenantContext);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }
}

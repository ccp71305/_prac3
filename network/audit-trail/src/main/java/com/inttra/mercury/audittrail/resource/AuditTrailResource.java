package com.inttra.mercury.audittrail.resource;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Path("/audittrail")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AuditTrailResource {

    private AuditTrailService auditTrailService;

    @Inject
    public AuditTrailResource(AuditTrailService auditTrailService) {
        this.auditTrailService = auditTrailService;
    }

    @GET
    @Path("/")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public AuditTrails findAuditTrails(@Valid @NotNull(message = "EntityType can not be null") @QueryParam("entityType") String entityType,
                                       @Valid @NotNull(message = "EntityId can not be null") @NotEmpty(message = "EntityId can not be empty") @Pattern(regexp = "^([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}|[1-9][0-9]*)$", message = "EntityId must be a valid UUID or positive integer") @QueryParam("entityId") String entityId,
                                       @QueryParam("batchsize") int batchSize,
                                       @QueryParam("offset") int offset) {
        return auditTrailService.findAuditTrails(EntityType.fromTypeCode(entityType), entityId, batchSize, offset);
    }
}

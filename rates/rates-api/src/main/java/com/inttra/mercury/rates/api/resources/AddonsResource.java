package com.inttra.mercury.rates.api.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Optional;

@Path("/addons")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Addons API")
public class AddonsResource {
    private final AddonRepository addonRepository;

    @Inject
    public AddonsResource(AddonRepository addonRepository) {
        this.addonRepository = addonRepository;
    }

    @GET
    @Path("/{id}")
    @Timed
    public Response addonById(
            @Context SecurityContext securityContext,
            @NotBlank @PathParam("id") String id) {
        try {
            Optional<CanonicalAddon> canonicalAddonOrEmpty = addonRepository.loadOne(id);
            return canonicalAddonOrEmpty
                    .map(canonicalAddon -> Response.ok(canonicalAddon).build())
                    .orElse(Response.status(Response.Status.NOT_FOUND).build());
        } catch (Exception ex) {
            log.error("addonById", ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(ex).build();
        }
    }
}

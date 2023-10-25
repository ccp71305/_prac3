package com.inttra.mercury.dgs.resources;

import com.amazonaws.util.StringUtils;
import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.service.DGSService;

import com.google.inject.Inject;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/dgs")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DGSResource {

    private final DGSService dgsService;

    @Inject
    public DGSResource(DGSService dgsService) {
        this.dgsService = dgsService;
    }

    @GET
    @Timed
    @Path("/search")
    public List<DGSDetails> searchDGS(@QueryParam("input") String input) {
        if (!StringUtils.isNullOrEmpty(input)) {
            return dgsService.searchDGS(input);
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/undg/{undg}")
    public DGSDetails getDGSDetails(@NotNull @PathParam("undg") String undg, @QueryParam("variant") String variant) {
        DGSDetails dgsDetails = dgsService.getDGSByUndgNumberAndVariant(undg, variant);
      if (null == dgsDetails) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return dgsDetails;
    }
}

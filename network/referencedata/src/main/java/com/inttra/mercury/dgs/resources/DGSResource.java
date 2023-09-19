package com.inttra.mercury.dgs.resources;

import com.amazonaws.util.StringUtils;
import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.service.DGSService;

import com.google.inject.Inject;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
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

    @PUT
    @Path("/imdg/status")
    public String updateDGSStatus(@NotNull @QueryParam("imdg") String imdg,@NotNull @QueryParam("status") String status) {
        int rowsUpdated = dgsService.updateActiveStatus(imdg, status);
        return rowsUpdated+" rows updated.";
    }

    @GET
    @Path("/imdg/status/count")
    public Integer getStatusCount(@NotNull @QueryParam("status") String status) {
        return dgsService.getStatusCount(status);

    }


}

package com.inttra.mercury.manage.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.manage.geography.services.GeographyManagementService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;

@Singleton
@Path("/reference/geography/manage")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyManagementResource {

    private final GeographyManagementService geographyManagementService;

    @Inject
    public GeographyManagementResource(GeographyManagementService geographyManagementService) {
        this.geographyManagementService = geographyManagementService;
    }


    @GET
    @Timed
    @Path("/export")
    @Produces("application/vnd.ms-excel")
    //role need to add
    public Response exportGeographyData() {
        StreamingOutput streamingOutput = this.geographyManagementService.getGeographyDataToExport();

        return Response.ok(streamingOutput)
                .header("Content-Type", "application/vnd.ms-excel")
                .header("Content-Disposition", "attachment; filename=GeoMasterData.xlsx")
                .build();
    }
}

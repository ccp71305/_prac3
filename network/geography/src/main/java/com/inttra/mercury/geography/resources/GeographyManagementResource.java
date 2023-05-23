package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.services.GeographyManagementService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
@Path("/reference/geography/managedata")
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
        return this.geographyManagementService.getGeographyDataToExport();
    }
}

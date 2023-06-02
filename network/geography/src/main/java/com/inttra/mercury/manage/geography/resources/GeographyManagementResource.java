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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Singleton
@Path("/reference/geography/manage")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyManagementResource {

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String GEO_MASTER_DATA_FILE_NAME = "GeographyExport-$";
    private static final String GEO_MASTER_DATA_FILE_EXTENSION = ".xlsx";

    private final GeographyManagementService geographyManagementService;

    @Inject
    public GeographyManagementResource(GeographyManagementService geographyManagementService) {
        this.geographyManagementService = geographyManagementService;
    }


    @GET
    @Timed
    @Path("/export")
    @Produces(APPLICATION_EXCEL)
    //role need to add
    public Response exportGeographyData() {
        StreamingOutput streamingOutput = this.geographyManagementService.getGeographyDataToExport();
        String fileName = GEO_MASTER_DATA_FILE_NAME +
                          LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                          GEO_MASTER_DATA_FILE_EXTENSION;
        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .build();
    }
}

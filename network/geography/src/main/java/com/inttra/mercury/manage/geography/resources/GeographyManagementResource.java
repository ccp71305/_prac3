package com.inttra.mercury.manage.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.manage.geography.services.GeographyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.StreamingOutput;
import java.io.InputStream;

@Singleton
@Path("/reference/geography/manage")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyManagementResource {

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String GEO_MASTER_DATA_FILE_NAME = "GeoMasterData.xlsx";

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

        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + GEO_MASTER_DATA_FILE_NAME)
                .build();
    }


    @POST
    @Timed
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    //role need to add
    public Response uploadGeographyData(@Context SecurityContext securityContext,
                                        @FormDataParam("file") InputStream uploadedInputStream,
                                        @FormDataParam("file") FormDataContentDisposition fileDetail) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        this.geographyManagementService.uploadGeographyData(loggedInUser, uploadedInputStream, fileDetail);

        return Response.status(Response.Status.OK).entity("File uploaded successfully").build();
    }
}

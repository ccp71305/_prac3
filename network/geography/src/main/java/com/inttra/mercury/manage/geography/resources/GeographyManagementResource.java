package com.inttra.mercury.manage.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.manage.geography.model.Audit;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.FileImports;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.services.GeographyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.annotation.security.RolesAllowed;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.StreamingOutput;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Singleton
@Path("/reference/geography/manage")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyManagementResource {

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    public static final String GEO_MASTER_DATA_FILE_NAME = "GeographyExport-";
    public static final String GEO_MASTER_DATA_FILE_EXTENSION = ".xlsx";
    private static final Integer INTTRA_COMPANY_ID = 1000;

    private final GeographyManagementService geographyManagementService;

    @Inject
    public GeographyManagementResource(GeographyManagementService geographyManagementService) {
        this.geographyManagementService = geographyManagementService;
    }


    @GET
    @Timed
    @Path("/export")
    @Produces(APPLICATION_EXCEL)
    public Response exportGeographyData(@Context SecurityContext securityContext) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equals(loggedInUser.getCompanyId())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .build();
        }
        StreamingOutput streamingOutput = this.geographyManagementService.getGeographyDataToExport();
        String fileName = GEO_MASTER_DATA_FILE_NAME +
                          LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                          GEO_MASTER_DATA_FILE_EXTENSION;
        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .build();
    }

    /**
     * To import geography excel file
     *
     * @param securityContext
     * @param request
     * @param uploadedInputStream
     * @param fileDetail
     * @return
     * @throws Exception
     * */
    @POST
    @Timed
    @Path("/import")
    @Consumes({MediaType.MULTIPART_FORM_DATA})
    @RolesAllowed({"CONTENT_MANAGER"})
    public void uploadGeographyData(@Context SecurityContext securityContext, @Context HttpServletRequest request,
                                    @Valid @NotNull @FormDataParam("file") InputStream uploadedInputStream,
                                    @Valid @NotNull @FormDataParam("file") FormDataContentDisposition fileDetail) throws Exception {
        /*
         * 1. get loggedInUser info
         * 2. call geographyManagementService uploadGeographyFile(loggedInUser, fileInputStream, fileName, fileSizeInBytes)
         * */
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        this.geographyManagementService.uploadGeographyFile(loggedInUser, uploadedInputStream, fileDetail.getFileName(), getContentLengthInBytes(request));
    }


    /**
     * To reprocess record of geography file which is not completed.
     *
     * @param securityContext
     * @param fileId
     * @return
     * */
    @POST
    @Timed
    @Path("/reprocess/{fileId}")
    // add role content manger
    public void getGeographyFiles(@Context SecurityContext securityContext,
                                  @NotNull @PathParam("fileId") String fileId) {
        /*
         * 1. get loggedInUser info
         * 2. call geographyManagementService to reProcessFile(fileId)
         * */
    }


    /**
     * To export geography excel file based on fileID
     * Response will be streaming file data
     *
     * @param securityContext
     * @param fileId
     * @return Response
     * @throws Exception
     * */
    @GET
    @Timed
    @Path("/exportfile/{fileId}")
    @Produces(APPLICATION_EXCEL)
    public Response exportGeographyFile(@Context SecurityContext securityContext,
                                        @NotNull @PathParam("fileId") Integer fileId) {
        /*
         * 1. get loggedInUser info
         * 2. check user is inttra user (INTTRA_COMPANY_ID.equals(loggedInUser.getCompanyId())
         *       if user invalid, send FORBIDDEN response
         * 3. call geographyManagementService getGeographyDataToExport(fileId) which return StreamingOutput
         * 4. generate & send Response with StreamingOutput obj.
         * */

        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equals(loggedInUser.getCompanyId())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .build();
        }

        String fileName = this.geographyManagementService.getGeographyFileName(fileId);

        StreamingOutput streamingOutput = this.geographyManagementService.getGeographyDataToExport(fileId);

        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .build();
    }


    /**
     * To get all files details
     *
     * @param batchSize
     * @param offset
     * @return list of GeographyFileDetails
     * */
    @GET
    @Timed
    @Path("/files")
    public FileImports getGeographyFiles(@QueryParam("batchSize") @DefaultValue("50") int batchSize,
                                         @QueryParam("offset") int offset) {
        /*
         *  return response of service call geographyManagementService getAllGeographyFiles(batchSize, offset);
         * */
        return this.geographyManagementService.getAllGeographyFiles(batchSize, offset);
    }

    @GET
    @Timed
    @Path("/audit/{auditType}")
    public List<Audit> findGeographyStagingAudit(@NotNull @PathParam("auditType") String auditType,
                                                 @QueryParam("importStatus") String importStatus,
                                                 @QueryParam("action") String action,
                                                 @QueryParam("fileName") String fileName,
                                                 @QueryParam("limit") int limit,
                                                 @QueryParam("offset") int offset) {
        return geographyManagementService.findGeographyStagingAudit(auditType, importStatus, action, fileName, limit, offset);
    }

    @PUT
    @Timed
    @Path("/importvalidations")
    @RolesAllowed({"GEO_MGMT_ADMIN"})
    public void initiateImportValidations() {
        geographyManagementService.initiateImportValidations();
    }


    @GET
    @Timed
    @Path("/{geographyType}")
    @RolesAllowed({"CONTENT_MGMT_ADMIN", "GEO_MGMT_ADMIN"})
    public GeographyStagingDetails getGeographyData(@NotNull @PathParam("geographyType") GeographyType geographyType,
                                                    @QueryParam("fileName") String filename,
                                                    @QueryParam("importStatus") GeographyImportStatus importStatus,
                                                    @QueryParam("batchSize") int batchSize,
                                                    @QueryParam("offset") int offset) {
        if(importStatus == null) {
            importStatus = GeographyImportStatus.PENDING_APPROVAL;
        }
        return this.geographyManagementService.getGeographyData(geographyType, filename, importStatus, batchSize, offset);
    }

    @GET
    @Timed
    @Path("/compare/{stagingId}")
    @RolesAllowed({"CONTENT_MGMT_ADMIN", "GEO_MGMT_ADMIN"})
    public ComparedGeographyDetail getComparedGeographyData(@NotNull @PathParam("stagingId") int stagingId) throws IOException {
        return this.geographyManagementService.getComparedGeographyData(stagingId);
    }

    @PUT
    @Timed
    @Path("/download")
    @RolesAllowed({"CONTENT_MGMT_ADMIN", "GEO_MGMT_ADMIN"})
    public Response getUploadedFile(@QueryParam("stagingId") int stagingId, @QueryParam("auditId") int auditId) throws URISyntaxException {
        return Response
                .temporaryRedirect(new URI(geographyManagementService.getUploadFilePresignedUrl(stagingId, auditId)))
                .build();
    }


    private long getContentLengthInBytes(HttpServletRequest request) {
        if(request != null) {
            String value = request.getHeader("Content-Length");
            if(!Strings.isNullOrEmpty(value) && NumberUtils.isCreatable(value)) {
                return NumberUtils.toLong(value);
            }
        }
        return 0L;
    }
}

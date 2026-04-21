package com.inttra.mercury.commercialentity.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails;
import com.inttra.mercury.commercialentity.services.CommercialEntityImportService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.InputStream;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.apache.commons.lang3.math.NumberUtils;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/commercial-entity/import")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommercialEntityImportResource {

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String COMMERCIAL_ENTITY_IMPORT_RESULT_FILE_NAME = "CommercialEntityImportResult-";
    private static final String COMMERCIAL_ENTITY_EXPORT_FILE_EXTENSION = ".xlsx";

    private final CommercialEntityImportService commercialEntityImportService;

    @Inject
    public CommercialEntityImportResource(CommercialEntityImportService commercialEntityImportService) {
        this.commercialEntityImportService = commercialEntityImportService;
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public Response importCommercialEntityData(
            @Context SecurityContext securityContext,
            @Context HttpServletRequest request,
            @Valid @NotNull @FormDataParam("file") InputStream uploadedInputStream,
            @Valid @NotNull @FormDataParam("file") FormDataContentDisposition fileDetail)
            throws Exception {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        Integer fileId = commercialEntityImportService.uploadImportFile(
                inttraPrincipal,
                uploadedInputStream,
                fileDetail.getFileName(),
                getContentLengthInBytes(request));

        return Response.accepted(Map.of("fileId", fileId)).build();
    }

    @GET
    @Path("/files")
    public Response getImportFiles(
            @Context SecurityContext securityContext,
            @QueryParam("batchSize") @DefaultValue("50") int batchSize,
            @QueryParam("offset") @DefaultValue("0") int offset) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        return Response.ok(Map.of(
                "totalCount", commercialEntityImportService.getImportFilesTotalCount(),
                "results", commercialEntityImportService.getImportFiles(batchSize, offset)))
                .build();
    }

    @GET
    @Path("/{fileId}/staging")
    public CommercialEntityStagingDetails getStagingDetails(
            @Context SecurityContext securityContext,
            @NotNull @PathParam("fileId") Integer fileId,
            @QueryParam("importStatus") CommercialEntityImportStatus importStatus,
            @QueryParam("batchSize") @DefaultValue("50") int batchSize,
            @QueryParam("offset") @DefaultValue("0") int offset) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        return commercialEntityImportService.getStagingDetails(fileId, importStatus, batchSize, offset);
    }

    @GET
    @Path("/{fileId}/result")
    @Produces(APPLICATION_EXCEL)
    public Response getImportResult(
            @Context SecurityContext securityContext,
            @NotNull @PathParam("fileId") Integer fileId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        StreamingOutput streamingOutput = commercialEntityImportService.getResultExcel(fileId);
        String fileName = COMMERCIAL_ENTITY_IMPORT_RESULT_FILE_NAME
                + LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + COMMERCIAL_ENTITY_EXPORT_FILE_EXTENSION;

        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .build();
    }

    @GET
    @Path("/{fileId}/download")
    public Response getImportFileDownloadUrl(
            @Context SecurityContext securityContext,
            @NotNull @PathParam("fileId") Integer fileId) throws Exception {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        String presignedUrl = commercialEntityImportService.getImportFilePresignedUrl(fileId);
        return Response.temporaryRedirect(new URI(presignedUrl)).build();
    }

    private long getContentLengthInBytes(HttpServletRequest request) {
        if (request != null) {
            String value = request.getHeader("Content-Length");
            if (value != null && !value.isBlank() && NumberUtils.isCreatable(value)) {
                return NumberUtils.toLong(value);
            }
        }
        return 0L;
    }
}







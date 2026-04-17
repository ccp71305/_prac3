package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse;
import com.inttra.mercury.visibility.inbound.service.CargoVisibilityService;
import com.google.inject.Inject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.InputStream;
import java.util.List;

/**
 * REST API resource for cargo visibility operations
 * Delegates all business logic to CargoVisibilityService
 */
@Path("/cargo-visibility")
@Slf4j
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@Api(value = "Cargo Visibility API")
public class CargoVisibilityResource {

    // Constants for status and error messages
    private static final String STATUS_ERROR = "ERROR";
    private static final String MSG_NULL_OR_EMPTY_REQUEST = "Request body cannot be null or empty";
    private static final String MSG_CSV_REQUIRED = "CSV file is required";
    private static final String MSG_INVALID_FILE_FORMAT = "Invalid file format. Only CSV files are accepted";
    private static final String MSG_PROCESSING_FAILED = "Failed to process request: %s";

    private final CargoVisibilityService cargoVisibilityService;


    /**
     * Submit cargo visibility data in JSON format (bulk)
     *
     * @param sc       SecurityContext for authentication
     * @param requests List of CargoVisibilityRequest containing carrier_scac, booking_number, bill_of_lading_number, and optional start_location_unloc, end_location_unloc
     * @return CargoVisibilityResponse with processing status
     */
    @POST
    @Timed
    @Path("/submit/json")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @ApiOperation(
            value = "Submit cargo visibility data in JSON format (bulk)",
            notes = "Accepts an array of cargo visibility records with carrier SCAC, booking number, bill of lading number, and optional start/end location UNLOC codes",
            response = CargoVisibilityResponse.class
    )
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")
    })
    public Response submitCargoVisibilityJson(@Context SecurityContext sc, @Valid List<CargoVisibilityRequest> requests) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        log.info("Received JSON bulk cargo visibility submission from company: {} with {} records",
                actor.getCompanyId(), requests != null ? requests.size() : 0);

        // Validate request
        if (requests == null || requests.isEmpty()) {
            return buildErrorResponse(Response.Status.BAD_REQUEST, MSG_NULL_OR_EMPTY_REQUEST);
        }

        try {
            // Delegate to service
            CargoVisibilityBatchResponse response = cargoVisibilityService.processJsonSubmission(requests, actor);
            int processedCount = response.getItems() != null ? response.getItems().size() : 0;
            log.info("Successfully processed {} records for company: {}", processedCount, actor.getCompanyId());
            return Response.ok(response).build();
        } catch (Exception e) {
            return handleException(e, actor, "JSON submission");
        }
    }

    /**
     * Submit cargo visibility data in CSV format
     *
     * @param sc          SecurityContext for authentication
     * @param inputStream CSV file input stream
     * @param fileDetail  File metadata including filename
     * @return CargoVisibilityBatchResponse with processing status
     */
    @POST
    @Timed
    @Path("/submit/csv")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @ApiOperation(
            value = "Submit cargo visibility data in CSV format",
            notes = "Accepts CSV file with headers: carrier_scac, booking_number, bill_of_lading_number, and optionally start_location_unloc, end_location_unloc. Each row represents one cargo visibility entry.",
            response = CargoVisibilityBatchResponse.class
    )
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "file", value = "CSV file to upload", required = true, dataType = "file", paramType = "formData")
    })
    public Response submitCargoVisibilityCsv(@Context SecurityContext sc,
                                             @Valid @NotNull @FormDataParam("file") InputStream inputStream,
                                             @Valid @NotNull @FormDataParam("file") FormDataContentDisposition fileDetail) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        log.info("Received CSV cargo visibility submission from company: {}, filename: {}",
                actor.getCompanyId(), fileDetail.getFileName());

        // Validate file
        if (inputStream == null) {
            return buildErrorResponse(Response.Status.BAD_REQUEST, MSG_CSV_REQUIRED);
        }

        // Validate file extension
        String fileName = fileDetail.getFileName();
        if (fileName == null || !fileName.toLowerCase().endsWith(".csv")) {
            return buildErrorResponse(Response.Status.BAD_REQUEST, MSG_INVALID_FILE_FORMAT);
        }

        try {
            // Delegate to service
            CargoVisibilityBatchResponse response = cargoVisibilityService.processCsvSubmission(inputStream, actor);
            int processedCount = response.getItems() != null ? response.getItems().size() : 0;
            log.info("Successfully processed {} records from CSV for company: {}", processedCount, actor.getCompanyId());
            return Response.ok(response).build();
        } catch (Exception e) {
            return handleException(e, actor, "CSV submission");
        }
    }

    /**
     * Build error response with consistent format
     *
     * @param status  HTTP status code
     * @param message Error message
     * @return Response with error details
     */
    private Response buildErrorResponse(Response.Status status, String message) {
        CargoVisibilityBatchResponse errorResponse = CargoVisibilityBatchResponse.builder()
                .status(STATUS_ERROR)
                .message(message)
                .build();
        return Response.status(status).entity(errorResponse).build();
    }

    /**
     * Handle exceptions consistently for both JSON and CSV submissions
     *
     * @param e       The exception that occurred
     * @param actor   The authenticated user principal
     * @param context Context description (e.g., "JSON submission", "CSV submission")
     * @return Response with appropriate error status and message
     */
    private Response handleException(Exception e, InttraPrincipal actor, String context) {
        if (e instanceof CargoVisibilityPermissionException) {
            log.error("Company {} not authorized for cargo visibility: {}",
                actor.getCompanyId(), context, e);
            return buildErrorResponse(Response.Status.FORBIDDEN,
                String.format(MSG_PROCESSING_FAILED, e.getMessage()));
        }

        log.error("Error processing cargo visibility {}: {}", context, e.getMessage(), e);
        return buildErrorResponse(Response.Status.INTERNAL_SERVER_ERROR,
            String.format(MSG_PROCESSING_FAILED, e.getMessage()));
    }
}
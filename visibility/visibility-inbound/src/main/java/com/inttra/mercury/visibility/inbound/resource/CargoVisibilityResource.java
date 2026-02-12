package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse;
import com.inttra.mercury.visibility.inbound.service.CargoVisibilityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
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
@Api(value = "Cargo Visibility API")
public class CargoVisibilityResource {

    private final CargoVisibilityService cargoVisibilityService;

    @Inject
    public CargoVisibilityResource(CargoVisibilityService cargoVisibilityService) {
        this.cargoVisibilityService = cargoVisibilityService;
    }

    /**
     * Submit cargo visibility data in JSON format (bulk)
     *
     * @param sc       SecurityContext for authentication
     * @param requests List of CargoVisibilityRequest containing carrier_scac, booking_number, and bill_of_lading_number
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
            notes = "Accepts an array of cargo visibility records with carrier SCAC, booking number, and bill of lading number",
            response = CargoVisibilityResponse.class
    )
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")
    })
    public Response submitCargoVisibilityJson(@Context SecurityContext sc, @Valid List<CargoVisibilityRequest> requests) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        log.info("Received JSON bulk cargo visibility submission from company: {} with {} records",
                actor.getCompanyId(), requests != null ? requests.size() : 0);
        return Response.accepted().build();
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
            notes = "Accepts CSV file with headers: carrier_scac, booking_number, bill_of_lading_number. Each row represents one cargo visibility entry.",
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

        return Response.accepted().build();
    }
}


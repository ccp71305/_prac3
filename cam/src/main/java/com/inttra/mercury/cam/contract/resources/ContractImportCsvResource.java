package com.inttra.mercury.cam.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.CsvImportValidationException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractImportCsvService;
import com.inttra.mercury.resources.HttpStatus;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.InputStream;
import java.util.List;

@Singleton
@Path("/contracts/importcsv")
@Slf4j
@Produces(MediaType.APPLICATION_JSON)
public class ContractImportCsvResource {
    private final ContractImportCsvService contractImportCsvService;

    @Inject
    public ContractImportCsvResource(ContractImportCsvService contractImportCsvService) {
        this.contractImportCsvService = contractImportCsvService;
    }

    @Timed
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"CONTRACT_EDIT"})
    public Response importContracts(@FormDataParam("file") InputStream fileInputStream,
                                    @Context SecurityContext securityContext) {

        if (fileInputStream == null) {
            throw new WebApplicationException("No file parameter specified.", Response.Status.BAD_REQUEST);
        }
        User user = (User) securityContext.getUserPrincipal();
        try {
            List<Contract> contractImportItems = contractImportCsvService.importContracts(user, fileInputStream);
            return Response.ok()
                    .entity(contractImportItems)
                    .build();
        } catch (CsvImportValidationException e) {
            return Response.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .entity(e.getInvalidItems())
                    .build();
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}

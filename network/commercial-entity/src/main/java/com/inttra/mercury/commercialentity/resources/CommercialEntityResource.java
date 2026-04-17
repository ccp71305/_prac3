package com.inttra.mercury.commercialentity.resources;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityExportRequest;
import com.inttra.mercury.commercialentity.model.CommericalEntityStatusType;
import com.inttra.mercury.commercialentity.model.ContractStatusType;
import com.inttra.mercury.commercialentity.services.CommercialEntityService;
import com.inttra.mercury.commercialentity.util.ValidationUtil;

import org.apache.commons.lang3.StringUtils;

import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/commercial-entity")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CommercialEntityResource {

    private static final int MAX_STANDARD_FIELD_LENGTH = 256;
    private static final int MAX_ADDITIONAL_INFO_LENGTH = 1024;
    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String COMMERCIAL_ENTITY_EXPORT_FILE_NAME = "CommercialEntityExport-";
    private static final String COMMERCIAL_ENTITY_EXPORT_FILE_EXTENSION = ".xlsx";

    private final CommercialEntityService commercialEntityService;

    @Inject
    public CommercialEntityResource(CommercialEntityService commercialEntityService) {
        this.commercialEntityService = commercialEntityService;
    }

    @GET
    @Path("/search")
    public List<CommercialEntity> searchCommercialEntity(@Context SecurityContext securityContext,
            @QueryParam("inttraCompanyId") Integer inttraCompanyId,
            @QueryParam("companyLegalName") String companyLegalName,
            @QueryParam("country") String country,
            @QueryParam("city") String city) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        
        return commercialEntityService.searchCommercialEntity(
                inttraCompanyId,
                StringUtils.trimToNull(companyLegalName),
                StringUtils.trimToNull(country),
                StringUtils.trimToNull(city));
    }

    @GET
    @Path("/contract/search")
    public List<CommercialEntityContract> searchContracts(@Context SecurityContext securityContext,
            @QueryParam("contractNameOrNumber") String contractNameOrNumber) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        String normalizedContractNameOrNumber = StringUtils.trimToNull(contractNameOrNumber);
        if (normalizedContractNameOrNumber == null) {
            throw new WebApplicationException("Search parameter must be provided",
                    Response.Status.BAD_REQUEST);
        }

        return commercialEntityService.searchContracts(normalizedContractNameOrNumber);
    }

    @GET
    @Path("/{commercialEntityId}")
    public CommercialEntity getCommercialEntity(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
       
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be greater than 0", Response.Status.BAD_REQUEST);
        }

        CommercialEntity commercialEntity = commercialEntityService.getCommercialEntity(commercialEntityId);
        if (commercialEntity == null) {
            throw new WebApplicationException("Commercial Entity not found for id: " + commercialEntityId,
                    Response.Status.NOT_FOUND);
        }

        return commercialEntity;
    }

    @PUT
    @Path("/{commercialEntityId}")
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public CommercialEntity editCommercialEntity(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId,
            CommercialEntity commercialEntity) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be greater than 0", Response.Status.BAD_REQUEST);
        }
        
        if (commercialEntity == null) {
            throw new WebApplicationException("CommercialEntity payload must be provided", Response.Status.BAD_REQUEST);
        }
        
        if (!commercialEntityId.equals(commercialEntity.getId())) {
            throw new WebApplicationException("Path parameter commercialEntityId does not match payload commercialEntity id",
                    Response.Status.BAD_REQUEST);
        }
        
        validateCommercialEntity(commercialEntity);


        return commercialEntityService.editCommercialEntity(commercialEntityId, commercialEntity, inttraPrincipal);
    }

    @PUT
    @Path("/{commercialEntityId}/mapCompanies")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntity mapCompanies(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId,
            CommercialEntity commercialEntity) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be greater than 0", Response.Status.BAD_REQUEST);
        }
        
        if (commercialEntity == null) {
            throw new WebApplicationException("CommercialEntity payload must be provided", Response.Status.BAD_REQUEST);
        }

        if(!commercialEntityId.equals(commercialEntity.getId())) {
            throw new WebApplicationException("Path parameter commercialEntityId does not match payload commercialEntity id",
                    Response.Status.BAD_REQUEST);

        }
        if (commercialEntity.getNetworkParticipants() == null
                || commercialEntity.getNetworkParticipants().isEmpty()) {
            throw new WebApplicationException("At least one network participant must be provided",
                    Response.Status.BAD_REQUEST);
        }

        commercialEntity.setNetworkParticipants(getUniqueNetworkParticipantsById(commercialEntity.getNetworkParticipants()));

        return commercialEntityService.mapCompanies(commercialEntityId, commercialEntity,inttraPrincipal);
    }

    private List<NetworkParticipant> getUniqueNetworkParticipantsById(List<NetworkParticipant> networkParticipants) {
        Map<Integer, NetworkParticipant> uniqueById = new LinkedHashMap<>();
        for (NetworkParticipant participant : networkParticipants) {
            if (!uniqueById.containsKey(participant.getId())) {
                uniqueById.put(participant.getId(), participant);
            }
        }
        return new ArrayList<>(uniqueById.values());
    }

    @PUT
    @Path("/{commercialEntityId}/mapContracts")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntity mapContracts(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId,
            CommercialEntity commercialEntity) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be provided", Response.Status.BAD_REQUEST);
        }
        
        if (commercialEntity == null) {
            throw new WebApplicationException("CommercialEntity payload must be provided", Response.Status.BAD_REQUEST);
        }

        if(!commercialEntityId.equals(commercialEntity.getId())) {
            throw new WebApplicationException("Path parameter commercialEntityId does not match payload commercialEntity id",
                    Response.Status.BAD_REQUEST);

        }
        if (commercialEntity.getContracts() == null
                || commercialEntity.getContracts().isEmpty()) {
            throw new WebApplicationException("At least one contract must be provided",
                    Response.Status.BAD_REQUEST);
        }

        commercialEntity.setContracts(getUniqueContractsById(commercialEntity.getContracts()));

        return commercialEntityService.mapContracts(commercialEntityId, commercialEntity,inttraPrincipal);
    }

    private List<CommercialEntityContract> getUniqueContractsById(List<CommercialEntityContract> contracts) {
        Map<Integer, CommercialEntityContract> uniqueById = new LinkedHashMap<>();
        for (CommercialEntityContract contract : contracts) {
            if (!uniqueById.containsKey(contract.getId())) {
                uniqueById.put(contract.getId(), contract);
            }
        }
        return new ArrayList<>(uniqueById.values());
    }

    @DELETE
    @Path("/{commercialEntityId}/demapCompanies")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntity demapCompanies(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId,
            @QueryParam("networkParticipantId") Integer networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be provided", Response.Status.BAD_REQUEST);
        }
        if (networkParticipantId == null || networkParticipantId <= 0) {
            throw new WebApplicationException("networkParticipantId must be provided", Response.Status.BAD_REQUEST);
        }

        return commercialEntityService.demapCompanies(commercialEntityId, networkParticipantId, inttraPrincipal);
    }

    @DELETE
    @Path("/{commercialEntityId}/demapContracts")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntity demapContracts(@Context SecurityContext securityContext,
            @PathParam("commercialEntityId") Integer commercialEntityId,
            @QueryParam("contractId") Integer contractId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (commercialEntityId == null || commercialEntityId <= 0) {
            throw new WebApplicationException("commercialEntityId must be provided", Response.Status.BAD_REQUEST);
        }
        if (contractId == null || contractId <= 0) {
            throw new WebApplicationException("contractId must be provided", Response.Status.BAD_REQUEST);
        }

        return commercialEntityService.demapContracts(commercialEntityId, contractId, inttraPrincipal);
    }

    @POST
    @Path("/contract")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntityContract createCommercialEntityContract(@Context SecurityContext securityContext,
            CommercialEntityContract commercialEntityContract) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        validateContract(commercialEntityContract);
     

        return commercialEntityService.createCommercialEntityContract(commercialEntityContract, inttraPrincipal);
    }

    @PUT
    @Path("/contract")
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntityContract updateCommercialEntityContract(@Context SecurityContext securityContext,
            CommercialEntityContract commercialEntityContract) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        validateContract(commercialEntityContract);
        if(commercialEntityContract.getId() == null || commercialEntityContract.getId() <= 0){   
            throw new WebApplicationException("contractId must be provided for update", Response.Status.BAD_REQUEST);
        }
        return commercialEntityService.updateCommercialEntityContract(commercialEntityContract, inttraPrincipal);
    }

    @GET
    @Path("/contract/{contractId}")
    public CommercialEntityContract getCommercialEntityContract(@Context SecurityContext securityContext,
            @PathParam("contractId") Integer contractId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
       
        if (contractId == null || contractId <= 0) {
            throw new WebApplicationException("contractId must be greater than 0", Response.Status.BAD_REQUEST);
        }

        CommercialEntityContract contract = commercialEntityService.getCommercialEntityContract(contractId);
        if (contract == null) {
            throw new WebApplicationException("Commercial Entity Contract not found for id: " + contractId,
                    Response.Status.NOT_FOUND);
        }
        return contract;
    }

    @PUT
    @Path("/export")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({APPLICATION_EXCEL, MediaType.APPLICATION_JSON})
    public Response exportCommercialEntityData(@Context SecurityContext securityContext,
            CommercialEntityExportRequest exportRequest) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        StreamingOutput streamingOutput = commercialEntityService.getCommercialEntityDataToExport(
                exportRequest != null ? exportRequest.getCommercialEntityIds() : null);
        String fileName = COMMERCIAL_ENTITY_EXPORT_FILE_NAME
                + LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + COMMERCIAL_ENTITY_EXPORT_FILE_EXTENSION;

        return Response.ok(streamingOutput)
                .header("Content-Type", APPLICATION_EXCEL)
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .build();
    }

    private void validateContract(CommercialEntityContract commercialEntityContract) {

        if (commercialEntityContract == null) {
            throw new WebApplicationException("Commercial Entity Contract cannot be null", Response.Status.BAD_REQUEST);
        }

        String contractNumber = StringUtils.trimToNull(commercialEntityContract.getContractNumber());
        if (contractNumber == null) {
            throw new WebApplicationException("contractNumber is required", Response.Status.BAD_REQUEST);
        }
        if (contractNumber.length() > 256) {
            throw new WebApplicationException("contractNumber must not exceed 256 characters",
                    Response.Status.BAD_REQUEST);
        }
        commercialEntityContract.setContractNumber(contractNumber);

        if (!ContractStatusType.isValid(commercialEntityContract.getContractStatus())) {
            throw new WebApplicationException("Invalid contract status: " + commercialEntityContract.getContractStatus(),
                    Response.Status.BAD_REQUEST);
        }
        commercialEntityContract
                .setContractStatus(ContractStatusType.fromValue(commercialEntityContract.getContractStatus()).getValue());

        if (commercialEntityContract.getStartDate() == null) {
            throw new WebApplicationException("startDate is required", Response.Status.BAD_REQUEST);
        }

        if (commercialEntityContract.getEndDate() != null
                && !commercialEntityContract.getEndDate().after(commercialEntityContract.getStartDate())) {
            throw new WebApplicationException("endDate must be greater than startDate", Response.Status.BAD_REQUEST);
        }

        
    }

    @POST
    @RolesAllowed({ "COMMERCIAL_ENTITY_PARTNER_MGR" })
    public CommercialEntity createCommercialEntity(@Context SecurityContext securityContext,
            CommercialEntity commercialEntity) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        validateCommercialEntity(commercialEntity);
        CommercialEntity returnValue = commercialEntityService.createCommercialEntity(commercialEntity,
                inttraPrincipal);
        return returnValue;
    }

    private void validateCommercialEntity(CommercialEntity commercialEntity) {
        if (commercialEntity == null) {
            throw new WebApplicationException("Commercial Entity cannot be null", Response.Status.BAD_REQUEST);
        }

        normalizeCommercialEntityFields(commercialEntity);

        if (StringUtils.isBlank(commercialEntity.getCompanyLegalName())) {
            throw new WebApplicationException("Commercial Entity name is required", Response.Status.BAD_REQUEST);
        }

        validateMaxLength(commercialEntity.getCompanyLegalName(), "companyLegalName", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getEnterpriseCode(), "enterpriseCode", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getTaxId(), "taxId", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getAdditionalInfo(), "additionalInfo", MAX_ADDITIONAL_INFO_LENGTH);

        if (!CommericalEntityStatusType.isValid(commercialEntity.getStatus())) {
            throw new WebApplicationException("Invalid commercial entity status: " + commercialEntity.getStatus(),
                    Response.Status.BAD_REQUEST);
        } else {
            commercialEntity.setStatus(CommericalEntityStatusType.fromValue(commercialEntity.getStatus()).getValue());
        }

        if (commercialEntity.getAddresses() == null || commercialEntity.getAddresses().isEmpty()) {
            throw new WebApplicationException("Billing address is required", Response.Status.BAD_REQUEST);
        }

        if (commercialEntity.getContacts() == null || commercialEntity.getContacts().isEmpty()) {
            throw new WebApplicationException("Business contact is required", Response.Status.BAD_REQUEST);
        }

        

        ValidationUtil.validateAndNormalizeAddress(commercialEntity.getAddresses());
        ValidationUtil.validatePrimaryAddressByType(commercialEntity.getAddresses());

        ValidationUtil.validateAndNormalizeContact(commercialEntity.getContacts());
        ValidationUtil.validatePrimaryContactByType(commercialEntity.getContacts());

        log.info("Commercial Entity validated successfully: {}", commercialEntity);
    }

    private void normalizeCommercialEntityFields(CommercialEntity commercialEntity) {
        commercialEntity.setCompanyLegalName(StringUtils.trimToNull(commercialEntity.getCompanyLegalName()));
        commercialEntity.setEnterpriseCode(StringUtils.trimToNull(commercialEntity.getEnterpriseCode()));
        commercialEntity.setTaxId(StringUtils.trimToNull(commercialEntity.getTaxId()));
        commercialEntity.setStatus(StringUtils.trimToNull(commercialEntity.getStatus()));
        commercialEntity.setAdditionalInfo(StringUtils.trimToNull(commercialEntity.getAdditionalInfo()));
    }

    private void validateMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new WebApplicationException(
                    fieldName + " must not exceed " + maxLength + " characters",
                    Response.Status.BAD_REQUEST);
        }
    }
}

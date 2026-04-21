package com.inttra.mercury.commercialentity.services;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import com.inttra.mercury.commercialentity.util.CommercialEntityExportUtil;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import org.apache.commons.lang3.StringUtils;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.mybatis.guice.transactional.Transactional;
import jakarta.ws.rs.core.StreamingOutput;

@Singleton
public class CommercialEntityService {
    private final CommercialEntityDao commercialEntityDao;
    private final MercuryCompanyService mercuryCompanyService;
    private final AuditTrailService auditTrailService;

    @Inject
    public CommercialEntityService(CommercialEntityDao commercialEntityDao,
            MercuryCompanyService mercuryCompanyService,
            AuditTrailService auditTrailService) {
        this.commercialEntityDao = commercialEntityDao;
        this.mercuryCompanyService = mercuryCompanyService;
        this.auditTrailService = auditTrailService;
    }

    public CommercialEntity getCommercialEntity(Integer commercialEntityId) {
        return commercialEntityDao.getCommercialEntity(commercialEntityId);
    }

    public List<CommercialEntity> searchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {

        Integer normalizedInttraCompanyId = Integer.valueOf(0).equals(inttraCompanyId) ? null : inttraCompanyId;
        String normalizedCompanyLegalName = StringUtils.trimToNull(companyLegalName);
        String normalizedCountry = StringUtils.trimToNull(country);
        String normalizedCity = StringUtils.trimToNull(city);

        if (normalizedInttraCompanyId == null
                && normalizedCompanyLegalName == null
                && normalizedCountry == null
                && normalizedCity == null) {
            throw new IllegalArgumentException("At least one search parameter must be provided");
        }

        return commercialEntityDao.searchCommercialEntity(
                normalizedInttraCompanyId,
                normalizedCompanyLegalName,
                normalizedCountry,
                normalizedCity);
    }

    public List<CommercialEntityContract> searchContracts(String contractNameOrNumber) {
        String normalizedContractNameOrNumber = StringUtils.trimToNull(contractNameOrNumber);

        if (normalizedContractNameOrNumber == null) {
            throw new IllegalArgumentException("Search parameter must be provided");
        }

        return commercialEntityDao.searchContracts(normalizedContractNameOrNumber);
    }

    @Transactional
    public CommercialEntity createCommercialEntity(CommercialEntity commercialEntity, InttraPrincipal inttraPrincipal) {

        buildCommercialEntity(commercialEntity, inttraPrincipal);
        CommercialEntity createdCommercialEntity = commercialEntityDao.insertCommercialEntity(commercialEntity);
        auditTrailService.addAuditTrails(createdCommercialEntity.getAuditTrailsOnCreation(inttraPrincipal));
        return createdCommercialEntity;
    }

    @Transactional
    public CommercialEntityContract createCommercialEntityContract(CommercialEntityContract commercialEntityContract,
            InttraPrincipal inttraPrincipal) {

        // Validate contractNumber uniqueness (case-insensitive)
        Long existingContractCount = commercialEntityDao.countCommercialEntityContractsByContractNumber(
                commercialEntityContract.getContractNumber());
        if (existingContractCount > 0) {
            throw new WebApplicationException("Contract with number : '" + commercialEntityContract.getContractNumber()
                    + "' already exists", Response.Status.BAD_REQUEST);
        }

        Date currentDate = new Date();
        commercialEntityContract.setId(null);
        commercialEntityContract.setCreatedBy(inttraPrincipal.calcFullName());
        commercialEntityContract.setUpdatedBy(inttraPrincipal.calcFullName());
        commercialEntityContract.setCreatedOn(currentDate);
        commercialEntityContract.setUpdatedOn(currentDate);

        commercialEntityDao.insertCommercialEntityContract(commercialEntityContract);
        return commercialEntityContract;
    }

    @Transactional
    public CommercialEntityContract updateCommercialEntityContract(CommercialEntityContract commercialEntityContract,
            InttraPrincipal inttraPrincipal) {
        CommercialEntityContract existingContract = commercialEntityDao.getCommercialEntityContract(commercialEntityContract.getId());
        if(existingContract == null){
            throw new WebApplicationException("Contract with id : '" + commercialEntityContract.getId()
                    + "' does not exist", Response.Status.BAD_REQUEST);
        }

        Long existingContractCount = commercialEntityDao.countCommercialEntityContractsByContractNumberExcludingId(
            commercialEntityContract.getContractNumber(), commercialEntityContract.getId());
        if (existingContractCount > 0) {
            throw new WebApplicationException("Another Contract with number : '" + commercialEntityContract.getContractNumber()
                + "' already exists", Response.Status.BAD_REQUEST);
        }
        
        Date currentDate = new Date();
        commercialEntityContract.setUpdatedBy(inttraPrincipal.calcFullName());
        commercialEntityContract.setUpdatedOn(currentDate);

        commercialEntityDao.updateCommercialEntityContract(commercialEntityContract);
        return commercialEntityDao.getCommercialEntityContract(commercialEntityContract.getId());
    }

    @Transactional
    public CommercialEntity editCommercialEntity(Integer commercialEntityId, CommercialEntity commercialEntity,
            InttraPrincipal inttraPrincipal) {
        // Verify entity exists
        CommercialEntity existingEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        if (existingEntity == null) {
            throw new WebApplicationException("Commercial Entity not found for id: " + commercialEntityId,
                    Response.Status.BAD_REQUEST);
        }

         Date currentDate = new Date();
      
        // Handle addresses: insert new, update existing, delete missing ones
        List<CommercialEntityAddress> existingAddresses = existingEntity.getAddresses() != null 
            ? existingEntity.getAddresses() 
            : Collections.emptyList();
        List<CommercialEntityAddress> incomingAddresses = commercialEntity.getAddresses();

        java.util.Set<Integer> existingAddressIds = new java.util.HashSet<>();
        for (CommercialEntityAddress existingAddress : existingAddresses) {
            if (existingAddress.getId() != null) {
                existingAddressIds.add(existingAddress.getId());
            }
        }

        // Collect Address IDs from incoming payload
        java.util.Set<Integer> incomingAddressIds = new java.util.HashSet<>();
        for (CommercialEntityAddress addr : incomingAddresses) {
            if (addr.getId() != null) {
                if (!existingAddressIds.contains(addr.getId())) {
                    throw new WebApplicationException(
                            "Address id " + addr.getId() + " does not exist or is not mapped to commercialEntityId "
                                    + commercialEntityId,
                            Response.Status.BAD_REQUEST);
                }
                incomingAddressIds.add(addr.getId());
            }
        }

        // Collect Contact IDs from incoming payload
        java.util.Set<Integer> existingContactIds = new java.util.HashSet<>();

                // Handle contacts: insert new, update existing, delete missing ones
        List<CommercialEntityContact> existingContacts = existingEntity.getContacts() != null 
            ? existingEntity.getContacts() 
            : Collections.emptyList();

        for (CommercialEntityContact existingContact : existingContacts) {
            if (existingContact.getId() != null) {
                existingContactIds.add(existingContact.getId());
            }
        }
        List<CommercialEntityContact> incomingContacts = commercialEntity.getContacts();
        java.util.Set<Integer> incomingContactIds = new java.util.HashSet<>();
        for (CommercialEntityContact contact : incomingContacts) {
            if (contact.getId() != null) {
                if (!existingContactIds.contains(contact.getId())) {
                    throw new WebApplicationException(
                            "Contact id " + contact.getId() + " does not exist or is not mapped to commercialEntityId "
                                    + commercialEntityId,
                            Response.Status.BAD_REQUEST);
                }
                incomingContactIds.add(contact.getId());
            }
        }



        // Insert new addresses (no ID)
        for (CommercialEntityAddress addr : incomingAddresses) {
            if (addr.getId() == null) {
                addr.setCreatedBy(inttraPrincipal.calcFullName());
                addr.setUpdatedBy(inttraPrincipal.calcFullName());
                addr.setCreatedOn(currentDate);
                addr.setUpdatedOn(currentDate);
                commercialEntityDao.insertCommercialEntityAddressAndMap(commercialEntityId, addr);
            }
        }

        // Update existing addresses (has ID)
        for (CommercialEntityAddress addr : incomingAddresses) {
            if (addr.getId() != null) {
                addr.setUpdatedBy(inttraPrincipal.calcFullName());
                addr.setUpdatedOn(currentDate);
                commercialEntityDao.updateCommercialEntityAddress(addr);
            }
        }

        // Delete addresses not in incoming payload
        for (CommercialEntityAddress addr : existingAddresses) {
            if (!incomingAddressIds.contains(addr.getId())) {
                commercialEntityDao.deleteCommercialEntityAddressAndMap(commercialEntityId, addr.getId());
            }
        }


  

        // Insert new contacts (no ID)
        for (CommercialEntityContact contact : incomingContacts) {
            if (contact.getId() == null) {
                contact.setCreatedBy(inttraPrincipal.calcFullName());
                contact.setUpdatedBy(inttraPrincipal.calcFullName());
                contact.setCreatedOn(currentDate);
                contact.setUpdatedOn(currentDate);
                commercialEntityDao.insertCommercialEntityContactAndMap(commercialEntityId, contact);
            }
        }

        // Update existing contacts (has ID)
        for (CommercialEntityContact contact : incomingContacts) {
            if (contact.getId() != null) {
                contact.setUpdatedBy(inttraPrincipal.calcFullName());
                contact.setUpdatedOn(currentDate);
                commercialEntityDao.updateCommercialEntityContact(contact);
            }
        }

        // Delete contacts not in incoming payload
        for (CommercialEntityContact contact : existingContacts) {
            if (!incomingContactIds.contains(contact.getId())) {
                commercialEntityDao.deleteCommercialEntityContactAndMap(commercialEntityId, contact.getId());
            }
        }

        // Update the base commercial entity
        commercialEntity.setUpdatedBy(inttraPrincipal.calcFullName());
        commercialEntity.setUpdatedOn(currentDate);
        commercialEntityDao.updateCommercialEntity(commercialEntity);
        CommercialEntity updatedCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        auditTrailService.addAuditTrails(existingEntity.getAuditTrailsOnUpdate(inttraPrincipal, updatedCommercialEntity));
        return updatedCommercialEntity;
    }

    @Transactional
    public CommercialEntity mapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity,
            InttraPrincipal inttraPrincipal) {
        validateNetworkParticipants(commercialEntity.getNetworkParticipants());
        CommercialEntity existingCommercialEntity = validateCommercialEntity(commercialEntity);
        validateCommercialEntityNetworkParticipantMapping(commercialEntityId,
                commercialEntity.getNetworkParticipants());
        commercialEntityDao.mapCompanies(commercialEntityId, commercialEntity, inttraPrincipal.calcFullName());
        CommercialEntity updatedCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        auditTrailService.addAuditTrails(existingCommercialEntity.getAuditTrailsOnUpdate(inttraPrincipal, updatedCommercialEntity));
        return updatedCommercialEntity;
    }

    @Transactional
    public CommercialEntity mapContracts(Integer commercialEntityId, CommercialEntity commercialEntity,
            InttraPrincipal inttraPrincipal) {
        CommercialEntity existingCommercialEntity = validateCommercialEntity(commercialEntity);
        validateContracts(commercialEntity.getContracts());
        validateCommercialEntityContractMapping(commercialEntityId, commercialEntity.getContracts());
        commercialEntityDao.mapContracts(commercialEntityId, commercialEntity, inttraPrincipal.calcFullName());
        CommercialEntity updatedCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        auditTrailService.addAuditTrails(existingCommercialEntity.getAuditTrailsOnUpdate(inttraPrincipal, updatedCommercialEntity));
        return updatedCommercialEntity;
    }

    private void validateCommercialEntityContractMapping(Integer commercialEntityId,
            List<CommercialEntityContract> contracts) {
        for (CommercialEntityContract contract : contracts) {
            List<Integer> mappedCommercialEntityIds = commercialEntityDao
                    .getMappedCommercialEntityIdsByContractId(contract.getId());
            if (mappedCommercialEntityIds == null || mappedCommercialEntityIds.isEmpty()) {
                continue;
            }

            if (mappedCommercialEntityIds.contains(commercialEntityId)) {
                throw new WebApplicationException(
                        "Contract  :  " +
                                contract.getContractName() + " (" + contract.getContractNumber() + ") is already mapped to this Commercial Entity",
                        Response.Status.BAD_REQUEST);
            }

            throw new WebApplicationException(
                    "Contract  : " + contract.getContractName() + " (" + contract.getContractNumber()
                            + ") is already mapped to another Commercial Entity",
                    Response.Status.BAD_REQUEST);
        }
    }

    private void validateContracts(List<CommercialEntityContract> contracts) {
        for (CommercialEntityContract contract : contracts) {
            CommercialEntityContract existingContract = commercialEntityDao.getCommercialEntityContract(contract.getId());
            if (existingContract == null) {
                throw new WebApplicationException("Invalid contract: " + contract.getId(),
                        Response.Status.BAD_REQUEST);
            }

            contract.setContractNumber(existingContract.getContractNumber());
            contract.setContractName(existingContract.getContractName());
        }
    }

    @Transactional
        public CommercialEntity demapCompanies(Integer commercialEntityId, Integer networkParticipantId,
            InttraPrincipal inttraPrincipal) {
        CommercialEntity existingCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        if (existingCommercialEntity == null) {
            throw new WebApplicationException("Commercial entity not found for id: " + commercialEntityId,
                    Response.Status.BAD_REQUEST);
        }

        List<Integer> mappedCommercialEntityIds = commercialEntityDao
                .getMappedCommercialEntityIdsByNetworkParticipantId(networkParticipantId);
        if (mappedCommercialEntityIds == null || mappedCommercialEntityIds.isEmpty()
                || !mappedCommercialEntityIds.contains(commercialEntityId)) {
            throw new WebApplicationException(
                    "Network participant : " + networkParticipantId + " is not mapped to the commercial entity: "
                            + existingCommercialEntity.getCompanyLegalName() + " with id: " + commercialEntityId,
                    Response.Status.BAD_REQUEST);
        }
        commercialEntityDao.demapCompanies(commercialEntityId, networkParticipantId);
        CommercialEntity updatedCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        auditTrailService.addAuditTrails(existingCommercialEntity.getAuditTrailsOnUpdate(inttraPrincipal, updatedCommercialEntity));
        return updatedCommercialEntity;
    }

    @Transactional
        public CommercialEntity demapContracts(Integer commercialEntityId, Integer contractId,
            InttraPrincipal inttraPrincipal) {
        CommercialEntity existingCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        if (existingCommercialEntity == null) {
            throw new WebApplicationException("Commercial entity not found for id: " + commercialEntityId,
                    Response.Status.BAD_REQUEST);
        }

        List<Integer> mappedCommercialEntityIds = commercialEntityDao
                .getMappedCommercialEntityIdsByContractId(contractId);
        if (mappedCommercialEntityIds == null || mappedCommercialEntityIds.isEmpty()
                || !mappedCommercialEntityIds.contains(commercialEntityId)) {
            throw new WebApplicationException(
                    "Contract : " + contractId + " is not mapped to the commercial entity: "
                            + existingCommercialEntity.getCompanyLegalName() + " with id: " + commercialEntityId,
                    Response.Status.BAD_REQUEST);
        }

        commercialEntityDao.demapContracts(commercialEntityId, contractId);
        CommercialEntity updatedCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntityId);
        auditTrailService.addAuditTrails(existingCommercialEntity.getAuditTrailsOnUpdate(inttraPrincipal, updatedCommercialEntity));
        return updatedCommercialEntity;
    }

    public void validateCommercialEntityNetworkParticipantMapping(Integer commercialEntityId,
            List<NetworkParticipant> networkParticipants) {
        for (NetworkParticipant participant : networkParticipants) {
            List<Integer> mappedCommercialEntityIds = commercialEntityDao
                    .getMappedCommercialEntityIdsByNetworkParticipantId(participant.getId());
            if (mappedCommercialEntityIds == null || mappedCommercialEntityIds.isEmpty()) {
                continue;
            }

            if (mappedCommercialEntityIds.contains(commercialEntityId)) {
                throw new WebApplicationException(
                        "Company  :  " +
                                participant.getName() + " (" + participant.getInttraCompanyId() + ") is already mapped to this Commercial Entity",
                        Response.Status.BAD_REQUEST);
            }

            throw new WebApplicationException(
                    "Company  : " + participant.getName() + " (" + participant.getInttraCompanyId()
                            + ") is already mapped to another Commercial Entity",
                    Response.Status.BAD_REQUEST);
        }
    }

    private CommercialEntity validateCommercialEntity(CommercialEntity commercialEntity) {
        CommercialEntity existingCommercialEntity = commercialEntityDao.getCommercialEntity(commercialEntity.getId());
        if (existingCommercialEntity == null) {
            throw new WebApplicationException("Commercial entity not found for id: " + commercialEntity.getId(),
                    Response.Status.BAD_REQUEST);
        }else{
            commercialEntity.setCompanyLegalName(existingCommercialEntity.getCompanyLegalName());
        }

        return existingCommercialEntity;
    }

    private void validateNetworkParticipants(List<NetworkParticipant> networkParticipants) {

        for (NetworkParticipant participant : networkParticipants) {
            NetworkParticipant networkParticipant = mercuryCompanyService
                    .getNetworkParticipantById(participant.getId());
            if (networkParticipant == null) {
                throw new WebApplicationException("Invalid network participant: " + participant.getId(),
                        Response.Status.BAD_REQUEST);
            }
            if (!"ACTIVE".equalsIgnoreCase(networkParticipant.getStatus())) {
                throw new WebApplicationException("Network participant is not active: " + participant.getId(),
                        Response.Status.BAD_REQUEST);

            }

            participant.setName(networkParticipant.getName());
            participant.setInttraCompanyId(networkParticipant.getInttraCompanyId());

        }
    }

    public CommercialEntityContract getCommercialEntityContract(Integer contractId) {
        return commercialEntityDao.getCommercialEntityContract(contractId);
    }

    public StreamingOutput getCommercialEntityDataToExport(List<Integer> commercialEntityIds) {
        return outputStream -> {
            try (Workbook workbook = new XSSFWorkbook()) {
                CommercialEntityExportUtil.buildExportWorkbook(workbook,
                        commercialEntityDao.exportCommercialEntities(commercialEntityIds));
                workbook.write(outputStream);
                outputStream.flush();
            } catch (IOException exception) {
                throw new WebApplicationException("Failed to generate commercial entity export file",
                        Response.Status.BAD_REQUEST);
            }
        };
    }

    private void buildCommercialEntity(CommercialEntity commercialEntity, InttraPrincipal inttraPrincipal) {
        Date currentDate = new Date();
        commercialEntity.setId(null);
        commercialEntity.setCreatedBy(inttraPrincipal.calcFullName());
        commercialEntity.setUpdatedBy(inttraPrincipal.calcFullName());
        commercialEntity.setCreatedOn(currentDate);
        commercialEntity.setUpdatedOn(currentDate);

        if (commercialEntity.getAddresses() != null) {
            commercialEntity.getAddresses().forEach(address -> {
                address.setId(null);
                address.setCreatedBy(inttraPrincipal.calcFullName());
                address.setUpdatedBy(inttraPrincipal.calcFullName());
                address.setCreatedOn(currentDate);
                address.setUpdatedOn(currentDate);
            });
        }

        if (commercialEntity.getContacts() != null) {
            commercialEntity.getContacts().forEach(contact -> {
                contact.setId(null);
                contact.setCreatedBy(inttraPrincipal.calcFullName());
                contact.setUpdatedBy(inttraPrincipal.calcFullName());
                contact.setCreatedOn(currentDate);
                contact.setUpdatedOn(currentDate);
            });
        }
    }

}






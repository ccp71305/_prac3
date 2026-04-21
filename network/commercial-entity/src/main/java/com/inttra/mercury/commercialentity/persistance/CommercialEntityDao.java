package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.List;

import org.mybatis.guice.transactional.Transactional;

@Singleton
public class CommercialEntityDao {

    private final CommercialEntityMapper commercialEntityMapper;

    @Inject
    public CommercialEntityDao(CommercialEntityMapper commercialEntityMapper) {
        this.commercialEntityMapper = commercialEntityMapper;
    }

    public CommercialEntity getCommercialEntity(Integer commercialEntityId) {
        return commercialEntityMapper.getCommercialEntity(commercialEntityId);
    }

    public List<CommercialEntity> searchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {
        return commercialEntityMapper.searchCommercialEntity(inttraCompanyId, companyLegalName, country, city);
    }

     public List<CommercialEntity> exportCommercialEntities(List<Integer> commercialEntityIds) {
        return commercialEntityMapper.exportCommercialEntities(commercialEntityIds);
    }

    public List<CommercialEntityContract> searchContracts(String contractNameOrNumber) {
        return commercialEntityMapper.searchContracts(contractNameOrNumber);
    }

    public List<Integer> getMappedCommercialEntityIdsByNetworkParticipantId(Integer networkParticipantId) {
        return commercialEntityMapper.getMappedCommercialEntityIdsByNetworkParticipantId(networkParticipantId);
    }

    public void mapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity, String createdBy) {
        commercialEntityMapper.mapCompanies(commercialEntityId, commercialEntity,createdBy,new java.util.Date());
    }

    public void mapContracts(Integer commercialEntityId, CommercialEntity commercialEntity, String createdBy) {
        commercialEntityMapper.mapContracts(commercialEntityId, commercialEntity, createdBy, new java.util.Date());
    }

    public void demapCompanies(Integer commercialEntityId, Integer networkParticipantId) {
        commercialEntityMapper.demapCompanies(commercialEntityId, networkParticipantId);
    }

    public void demapContracts(Integer commercialEntityId, Integer contractId) {
        commercialEntityMapper.demapContracts(commercialEntityId, contractId);
    }

    public List<Integer> getMappedCommercialEntityIdsByContractId(Integer contractId) {
        return commercialEntityMapper.getMappedCommercialEntityIdsByContractId(contractId);
    }

    public CommercialEntity insertCommercialEntity(CommercialEntity commercialEntity) {

        commercialEntityMapper.insertCommercialEntity(commercialEntity);

        insertAddresses(commercialEntity);
        insertContacts(commercialEntity);

        return commercialEntity;
    }

    public void updateCommercialEntity(CommercialEntity commercialEntity) {
        commercialEntityMapper.updateCommercialEntity(commercialEntity);
    }

    public CommercialEntityContract insertCommercialEntityContract(CommercialEntityContract commercialEntityContract) {
        commercialEntityMapper.insertCommercialEntityContract(commercialEntityContract);
        return commercialEntityContract;
    }

    public void updateCommercialEntityContract(CommercialEntityContract commercialEntityContract) {
        commercialEntityMapper.updateCommercialEntityContract(commercialEntityContract);
    }

    public Long countCommercialEntityContractsByContractNumber(String contractNumber) {
        return commercialEntityMapper.countCommercialEntityContractsByContractNumber(contractNumber);
    }

    public Long countCommercialEntityContractsByContractNumberExcludingId(String contractNumber, Integer contractId) {
        return commercialEntityMapper.countCommercialEntityContractsByContractNumberExcludingId(contractNumber, contractId);
    }

    public CommercialEntityContract getCommercialEntityContract(Integer contractId) {
        return commercialEntityMapper.getCommercialEntityContractById(contractId);
    }

    private void insertAddresses(CommercialEntity commercialEntity) {
        List<CommercialEntityAddress> addresses = commercialEntity.getAddresses();
        if (addresses == null || addresses.isEmpty()) {
            return;
        }

        for (CommercialEntityAddress address : addresses) {
            commercialEntityMapper.insertCommercialEntityAddress(address);
            commercialEntityMapper.insertCommercialEntityAddressMap(
                    commercialEntity.getId(),
                    address.getId(),
                    address.getCreatedBy(),
                    address.getCreatedOn()

            );
        }
    }

    private void insertContacts(CommercialEntity commercialEntity) {
        List<CommercialEntityContact> contacts = commercialEntity.getContacts();
        if (contacts == null || contacts.isEmpty()) {
            return;
        }

        for (CommercialEntityContact contact : contacts) {
            commercialEntityMapper.insertCommercialEntityContact(contact);
            commercialEntityMapper.insertCommercialEntityContactMap(
                    commercialEntity.getId(),
                    contact.getId(),
                    contact.getCreatedBy(),
                    contact.getCreatedOn());
        }
    }

    public void insertCommercialEntityAddress(CommercialEntityAddress address) {
        commercialEntityMapper.insertCommercialEntityAddress(address);
    }

    public void insertCommercialEntityAddressAndMap(Integer commercialEntityId, CommercialEntityAddress address) {
        commercialEntityMapper.insertCommercialEntityAddress(address);
        commercialEntityMapper.insertCommercialEntityAddressMap(
                commercialEntityId,
                address.getId(),
                address.getCreatedBy(),
                address.getCreatedOn());
    }

    public void updateCommercialEntityAddress(CommercialEntityAddress address) {
        commercialEntityMapper.updateCommercialEntityAddress(address);
    }

    public void deleteCommercialEntityAddressAndMap(Integer commercialEntityId, Integer addressId) {
        commercialEntityMapper.deleteCommercialEntityAddressMap(commercialEntityId, addressId);
        commercialEntityMapper.deleteCommercialEntityAddress(addressId);
    }

    public void insertCommercialEntityContact(CommercialEntityContact contact) {
        commercialEntityMapper.insertCommercialEntityContact(contact);
    }

    public void insertCommercialEntityContactAndMap(Integer commercialEntityId, CommercialEntityContact contact) {
        commercialEntityMapper.insertCommercialEntityContact(contact);
        commercialEntityMapper.insertCommercialEntityContactMap(
                commercialEntityId,
                contact.getId(),
                contact.getCreatedBy(),
                contact.getCreatedOn());
    }

    public void updateCommercialEntityContact(CommercialEntityContact contact) {
        commercialEntityMapper.updateCommercialEntityContact(contact);
    }

    public void deleteCommercialEntityContactAndMap(Integer commercialEntityId, Integer contactId) {
        commercialEntityMapper.deleteCommercialEntityContactMap(commercialEntityId, contactId);
        commercialEntityMapper.deleteCommercialEntityContact(contactId);
    }

    public void deleteCommercialEntityParticipantMapByCommercialEntityId(Integer commercialEntityId) {
         commercialEntityMapper.deleteCommercialEntityParticipantMapByCommercialEntityId(commercialEntityId);
    }

    public void deleteCommercialEntityContractMapByCommercialEntityId(Integer commercialEntityId) {
        commercialEntityMapper.deleteCommercialEntityContractMapByCommercialEntityId(commercialEntityId);
    }

}

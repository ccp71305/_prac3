package com.inttra.mercury.networkparticipant.persistence;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.Reward;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionIdentifierUpdate;
import com.inttra.mercury.networkparticipant.model.export.NetworkParticipantDetails;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import lombok.extern.java.Log;
import org.mybatis.guice.transactional.Transactional;

import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * {@inheritDoc}
 */
@Singleton
@Log
public class NetworkParticipantDao {

    private static final int MAX_DELETE_BATCH_SIZE = 25;

    @Inject
    private NetworkParticipantMapper mapper;

    @Inject
    private NetworkParticipantReadOnlyMapper readOnlyMapper;

    /**
     * Getting Network Participant by ID
     *
     * @param id
     * @return NetworkParticipant
     */
    public NetworkParticipant getNetworkParticipantById(final int id) {
        return mapper.selectById(id);
    }

    public List<NetworkParticipant> getNetworkParticipants(List<Integer> ids) {
        return mapper.selectByIds(ids);
    }

    public NetworkParticipant getNetworkParticipantByInttraCompanyId(String inttraCompanyId) {
        return mapper.selectByInttraCompanyId(inttraCompanyId);
    }

    public Integer getUserPreferredCompanyId(int userId) {
        return readOnlyMapper.getUserPreferredCompanyId(userId);
    }

    public List<NetworkParticipant> getAllActiveNetworkParticipants() {
        return mapper.selectAllActiveParticipants();
    }

    public List<NetworkParticipant> getNetworkParticipant(@NotNull NetworkParticipantSearchAttributes npSearchAtt) {
        return mapper.search(npSearchAtt);
    }

    public List<NetworkParticipant> getNetworkParticipantUMS(@NotNull NetworkParticipantSearchAttributes npSearchAtt) {
        return mapper.searchForUMS(npSearchAtt);
    }

    public List<NetworkParticipantDetails> getNetworkParticipantDetails(@NotNull NetworkParticipantSearchAttributes npSearchAtt) {
        return mapper.searchDetails(npSearchAtt);
    }

    public int searchNetworkParticipantTotalCount(@NotNull NetworkParticipantSearchAttributes npSearchAtt) {
        return mapper.searchCount(npSearchAtt);
    }

    /**
     * Replace {@link NetworkParticipant} for the matching Id
     *
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    @Transactional
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) {

        mapper.insert(networkParticipant);

        if (networkParticipant.getAddress() != null) {
            for (Address address : networkParticipant.getAddress()) {
                address.setNetworkParticipantId(networkParticipant.getId());
                address.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                address.setLastModifiedDateUtc(new Date());
                mapper.insertAddress(address);
            }
        }

        if (networkParticipant.getContact() != null) {
            Contact contact = networkParticipant.getContact();
            contact.setNetworkParticipantId(networkParticipant.getId());
            contact.setLastModifiedBy(networkParticipant.getLastModifiedBy());
            contact.setLastModifiedDateUtc(new Date());
            mapper.insertContact(contact);
        }

        upsertIdentifiers(networkParticipant);

        upsertParticipantModuleStatus(networkParticipant);

        if (networkParticipant.getNetworkFunction() != null) {
            for (NetworkFunction networkFunction : networkParticipant.getNetworkFunction()) {
                networkFunction.setNetworkParticipantId(networkParticipant.getId());
                networkFunction.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                networkFunction.setLastModifiedDateUtc(new Date());
                mapper.insertNetworkFunction(networkFunction);
            }
        }

        return getNetworkParticipantById(networkParticipant.getId());
    }

    private void upsertParticipantModuleStatus(NetworkParticipant networkParticipant) {
        if (networkParticipant.getModuleStatus() != null) {
            for (ParticipantModule participantModule : networkParticipant.getModuleStatus()) {
                participantModule.setNetworkParticipantId(networkParticipant.getId());
                participantModule.setMigratedDate(new Date());
                participantModule.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                participantModule.setLastModifiedDateUtc(new Date());
                mapper.upsertParticipantModule(participantModule);
            }
        }
    }

    /**
     * Updating network participant
     *
     * @param networkParticipant
     * @return NetworkParticipant
     * @throws IOException
     */
    @Transactional
    public NetworkParticipant upsertNetworkParticipant(NetworkParticipant networkParticipant) {
        networkParticipant.setLastModifiedDateUtc(new Date());
        mapper.update(networkParticipant);

        if (networkParticipant.getAddress() != null) {
            for (Address address : networkParticipant.getAddress()) {
                address.setNetworkParticipantId(networkParticipant.getId());
                address.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                address.setLastModifiedDateUtc(new Date());
                if (address.getId() == 0) {
                    mapper.insertAddress(address);
                } else {
                    address.setLastModifiedDateUtc(new Date());
                    mapper.updateAddress(address);
                }
            }
        }

        if (networkParticipant.getContact() != null) {
            Contact contact = networkParticipant.getContact();
            contact.setNetworkParticipantId(networkParticipant.getId());
            contact.setLastModifiedBy(networkParticipant.getLastModifiedBy());
            contact.setLastModifiedDateUtc(new Date());
            mapper.upsertContact(contact);
        }

        upsertIdentifiers(networkParticipant);

        upsertParticipantModuleStatus(networkParticipant);

        if (networkParticipant.getNetworkFunction() != null) {
            for (NetworkFunction networkFunction : networkParticipant.getNetworkFunction()) {
                networkFunction.setNetworkParticipantId(networkParticipant.getId());
                networkFunction.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                networkFunction.setLastModifiedDateUtc(new Date());
                mapper.upsertNetworkFunction(networkFunction);
            }
        }

        return getNetworkParticipantById(networkParticipant.getId());
    }

    private void upsertIdentifiers(NetworkParticipant networkParticipant) {
        if (networkParticipant.getIdentifier() != null) {
            for (Identifier<NetworkParticipantIdentifierType> identifier : networkParticipant.getIdentifier()) {
                identifier.setParentId(networkParticipant.getId());
                identifier.setLastModifiedBy(networkParticipant.getLastModifiedBy());
                identifier.setLastModifiedDateUtc(new Date());
                mapper.upsertIdentifier(identifier);
            }
        }
    }

    @Transactional
    public int deleteNetworkParticipant(int id) {
        mapper.deleteIdentifiers(id);
        mapper.deleteAddress(id);
        mapper.deleteNetworkFunction(id);
        mapper.deleteContact(id);
        mapper.deleteParticipantModule(id);
        mapper.deleteConnections(id);
        mapper.deleteEntitlements(id);
        mapper.deleteSourcePartnerships(id);
        mapper.deleteTargetPartnerships(id);
        return mapper.delete(id);
    }

    public void migrateModule(ParticipantModule participantModule) {
        List<ParticipantModule> participantModules = mapper.getParticipantModule(participantModule.getNetworkParticipantId());
        List<ParticipantModule> matchedModule = participantModules.stream()
                .filter(module -> module.getModule().equals(participantModule.getModule()))
                .collect(Collectors.toList());

        participantModule.setLastModifiedDateUtc(new Date());
        if (matchedModule.size() > 0) {
            participantModule.setId(matchedModule.get(0).getId());
            mapper.updateParticipantModule(participantModule);
        } else  {
            participantModule.setMigratedDate(new Date());
            mapper.insertParticipantModule(participantModule);
        }
    }

    public void unmigrateModule(int id, String module) {
        List<ParticipantModule> participantModules = mapper.getParticipantModule(id);
        List<ParticipantModule> matchedModule = participantModules.stream().filter(participantModule -> participantModule.getModule().equals(module)).collect(Collectors.toList());

        if (matchedModule != null || matchedModule.size() > 0) {
            mapper.deleteParticipantModuleById(matchedModule.get(0).getId());
        }
    }

    public List<ParticipantHierarchy> getAllChildren(Integer inttraCompanyId) {
        return mapper.getAllChildren(inttraCompanyId);
    }

    public List<ParticipantHierarchy> getAllChildrenByNetworkParticipantId(int parentNetworkParticipantId) {
        return mapper.getAllChildrenByNetworkParticipantId(parentNetworkParticipantId);
    }

    public String getLanguageName(String languageCode) {
        return mapper.getLanguageName(languageCode.toLowerCase());
    }

    public Reward getReward(String inttraCompanyId) {
        return mapper.getReward(inttraCompanyId);
    }

    public void updateGlobalId(NetworkParticipant networkParticipant) {
        mapper.updateGlobalId(networkParticipant);
    }

    public NetworkParticipantAttribute getParticipantAttributeById(int participantAttributeId) {
        return mapper.getParticipantAttributeById(participantAttributeId);
    }

    public List<NetworkParticipantAttribute> getParticipantAttributesByNetworkParticipantId(int networkParticipantId) {
        return readOnlyMapper.getParticipantAttributesByNetworkParticipantId(networkParticipantId);
    }

    public List<NetworkParticipantAttribute> getParticipantAttributes(int networkParticipantId, String attributeName) {
        return mapper.getParticipantAttributes(networkParticipantId, attributeName);
    }

    public void deleteParticipantAttribute(int participantAttributeId) {
        mapper.deleteParticipantAttribute(participantAttributeId);
    }

    public void deleteParticipantAttributes(List<Integer> participantAttributeIdList) {
        for (List<Integer> batchedList : Lists.partition(participantAttributeIdList, MAX_DELETE_BATCH_SIZE)) {
            mapper.deleteParticipantAttributes(batchedList);
        }
    }

    public NetworkParticipantAttribute updateParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        mapper.updateParticipantAttribute(networkParticipantAttribute);
        return mapper.getParticipantAttributeById(networkParticipantAttribute.getId());
    }

    public NetworkParticipantAttribute addParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        mapper.addParticipantAttribute(networkParticipantAttribute);
        return mapper.getParticipantAttributeById(networkParticipantAttribute.getId());
    }

    public NetworkParticipant updateNetworkParticipantCompanyName(NetworkParticipant networkParticipant) {
        mapper.updateCompanyName(networkParticipant);
        return getNetworkParticipantById(networkParticipant.getId());
    }

    public Address updateCompanyAddress(Address address, Integer networkParticipantId) {
        mapper.updateCompanyAddress(address);
        return mapper.getAddress(networkParticipantId);
    }

    public boolean doesNetworkParticipantExist(int networkParticipantId) {
        return mapper.getNetworkParticipantCountById(networkParticipantId) > 0;
    }

    public boolean doesNetworkParticipantExist(String inttraCompanyId) {
        return mapper.getNetworkParticipantCountByInttraCompanyId(inttraCompanyId) > 0;
    }

    public List<NetworkParticipant> getNetworkParticipantChildren(int parentNetworkParticipantId) {
        return readOnlyMapper.getNetworkParticipantChildren(parentNetworkParticipantId);
    }
    public List<NetworkParticipant> getActiveNetworkParticipantChildren(int parentNetworkParticipantId) {
        return readOnlyMapper.getActiveNetworkParticipantChildren(parentNetworkParticipantId);
    }

    public List<Integer> getChildrenNetworkParticipantIds(int parentNetworkParticipantId) {
        return readOnlyMapper.getChildrenNetworkParticipantIds(parentNetworkParticipantId);
    }

    public void upsertNetworkIdentifier(Identifier<NetworkParticipantIdentifierType> identifier) {
        mapper.upsertIdentifier(identifier);
    }
    public Optional<NetworkParticipant> getParentNetworkParticipant(int networkParticipantId){
        Optional<Integer> parentNetworkParticipantId= Optional.ofNullable(mapper.getParentNetworkParticipantId(networkParticipantId));
        if (parentNetworkParticipantId.isPresent()) {
            return Optional.ofNullable(mapper.selectById(parentNetworkParticipantId.get()));
        }
        return Optional.empty();
    }
    public ParticipantHierarchy getParticipantHierarchy(int inttraCompanyId, int companyLevel) {
        return mapper.getParticipantHierarchy(inttraCompanyId, companyLevel);
    }

    public List<ParticipantHierarchy> getAllParents(int inttraParentCompany) {
        return mapper.getAllParents(inttraParentCompany);
    }

    public int insertParent(int inttraParentCompany, int inttraCompany, int companyLevel){
        return mapper.insertParent(inttraParentCompany, inttraCompany, companyLevel);
    }

    public void removeParent(int inttraCompany, int companyLevel){
        mapper.removeParent(inttraCompany, companyLevel);
    }

    public int getImmediateParent(int inttraCompany, int companyLevel){
        return mapper.getImmediateParent(inttraCompany, companyLevel);
    }

    public void updateGlobalParent(int networkParticipantId, Integer globalNetworkParticipantId) {
        mapper.updateGlobalParent(networkParticipantId, globalNetworkParticipantId);
    }

    public Identifier<NetworkParticipantIdentifierType> getIdentifier(int id, String type) {
        return mapper.getIdentifierByType(id, type);
    }

    public int getIdentifierCount(String value, String type){
        return mapper.getIdentifierCount(value, type);
    }

    public SubscriptionIPF getSubscriptionIPF(String ipfId) {
        return mapper.getSubscriptionIPF(ipfId);
    }

    public Contact updateCompanyContact( Contact contactToUpdate, int networkParticipantId) {
        mapper.updateCompanyContact(contactToUpdate);
        return mapper.getContact(networkParticipantId);
    }

    public NetworkFunction getFunction(int networkParticipantId) {
        return mapper.getFunction(networkParticipantId);
    }

    public List<NetworkFunctionIdentifierUpdate> getAllNetworkFunctionsByNpID(int networkParticipantId) {
        return mapper.getAllNetworkFunctionsById(networkParticipantId);
    }

    public void deleteNetworkFunction(int id, String functionCode) {
        mapper.deleteNetworkFunctionFromAPI(id, functionCode);
    }

    public void updateNetworkFunction(NetworkFunctionIdentifierUpdate networkFunction){
        mapper.updateNetworkFunction(networkFunction);
    }

    public void insertNetworkFunction(NetworkFunctionIdentifierUpdate networkFunction){
        mapper.insertNetworkFunctionFromAPI(networkFunction);
    }

    public NetworkParticipant selectById(int Id){
        return mapper.selectById(Id);
    }

    public List<Integer> getfirstLevelChildren(int id) {
        return mapper.getfirstLevelChildren(id);
    }
}

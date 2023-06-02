package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;

import java.util.List;

public class EntitlementsDao {

    @Inject
    private NetworkParticipantEntitlementsMapper mapper;

    public void addEntitlement(Entitlement entitlement) {
        mapper.addEntitlement(entitlement);
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return mapper.getEntitlements(networkParticipantId);
    }

    public List<Entitlement> getAllEntitlements() {
        return mapper.getAllEntitlements();
    }

    public List<Entitlement> getFtpEntitlements() {
        return mapper.getFtpEntitlements();
    }

    public List<SubModule> getAllSubmodules() {
        return mapper.getAllSubmodules();
    }

    public void insertSubModuleEntitlement(SubModuleEntitlement subModuleEntitlement) {
        mapper.insertSubModuleEntitlement(subModuleEntitlement);
    }

    public void deleteSubModuleEntitlement(int subModuleEntitlementId) {
        mapper.deleteSubmoduleEntitlement(subModuleEntitlementId);
    }

    public List<SubModuleEntitlement> getSubModuleEntitlements(int networkParticipantId, ModuleType moduleType, boolean fromParent) {
        return fromParent ? mapper.getSubModuleEntitlementsFromParent(networkParticipantId, moduleType.name()) :
                mapper.getSubModuleEntitlements(networkParticipantId, moduleType.name());
    }

    public SubModuleEntitlement getSubModuleEntitlementById(int subModuleEntitlementId) {
        return mapper.getSubModuleEntitlementById(subModuleEntitlementId);
    }
}

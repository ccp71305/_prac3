package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;

import java.util.List;

public class EntitlementsDao {

    @Inject
    private NetworkParticipantEntitlementsMapper mapper;

    @Inject
    private NetworkParticipantEntitlementsReadOnlyMapper readOnlyMapper;

    public void addEntitlement(Entitlement entitlement) {
        mapper.addEntitlement(entitlement);
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return mapper.getEntitlements(networkParticipantId);
    }

    public List<Entitlement> getEntitlementsByGlobalId(Integer globalId) {
        return mapper.getEntitlementsByGlobalId(globalId);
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
        return getSubModuleEntitlements(networkParticipantId, moduleType, fromParent, true);
    }

    public List<SubModuleEntitlement> getSubModuleEntitlementsForGlobalId(int networkParticipantId, ModuleType moduleType) {
        return mapper.getSubModuleEntitlementsForGlobalId(networkParticipantId, moduleType.name());
    }

    public List<SubModuleEntitlement> getSubModuleEntitlements(int networkParticipantId, ModuleType moduleType, boolean fromParent, boolean readConsistent) {
        if(readConsistent) {
            return fromParent ? mapper.getSubModuleEntitlementsFromParent(networkParticipantId, moduleType.name()) :
                    mapper.getSubModuleEntitlements(networkParticipantId, moduleType.name());
        }
        else {
            return fromParent ? readOnlyMapper.getSubModuleEntitlementsFromParent(networkParticipantId, moduleType.name()) :
                    readOnlyMapper.getSubModuleEntitlements(networkParticipantId, moduleType.name());
        }
    }

    public SubModuleEntitlement getSubModuleEntitlementById(int subModuleEntitlementId) {
        return mapper.getSubModuleEntitlementById(subModuleEntitlementId);
    }

    public List<SubModule> getSubmodules(ModuleType moduleType) {
        return readOnlyMapper.getSubmodules(moduleType.name());
    }
}

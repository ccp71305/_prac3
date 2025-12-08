package com.inttra.mercury.cargo.visibility.networkservices.participant;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.ModuleType;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.SubModuleEntitlement;

import java.util.List;

@ImplementedBy(NetworkParticipantServiceImpl.class)
public interface NetworkParticipantService {

    List<SubModuleEntitlement> getCompanySubmoduleEntitlements(ModuleType moduleType, String companyId, boolean fromParent);
}

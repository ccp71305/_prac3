package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;

import java.util.List;
import java.util.Optional;

public interface ConnectionRulesReadService {

    Optional<ConnectionRule> getConnectionRuleById(String ruleId);

    Optional<ConnectionRule> getConnectionRuleForPartnerShip(CompanyInfo customerCompanyInfo, int carrierNetworkParticipantId);

    ParticipantLOA getParticipantLOA(int networkParticipantId);

    List<ConnectionRule> findConnectionRules(int networkParticipantId, String ruleName, Boolean status);

    List<ConnectionRule> findConnectionRulesByNetworkParticipantId(int networkParticipantId);

    ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(int networkParticipantId);

    List<DataField> getParticipantMasterDataFields(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles);
}

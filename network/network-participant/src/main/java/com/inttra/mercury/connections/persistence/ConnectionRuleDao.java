package com.inttra.mercury.connections.persistence;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class ConnectionRuleDao {

    private ConnectionRuleMapper connectionRuleMapper;

    @Inject
    public ConnectionRuleDao(ConnectionRuleMapper connectionRuleMapper) {
        this.connectionRuleMapper = connectionRuleMapper;
    }

    public List<ConnectionRule> find(int networkParticipantId, String ruleName, Boolean status) {
       List<ConnectionRule> connectionRuleList = connectionRuleMapper.getParticipantConnectionRule(networkParticipantId);

       if(!Strings.isNullOrEmpty(ruleName)) {
           connectionRuleList = connectionRuleList.stream().filter(connectionRule -> ruleName.equalsIgnoreCase(connectionRule.getRuleName()))
                   .collect(Collectors.toList());
       }

       if(status != null) {
           connectionRuleList = connectionRuleList.stream().filter(connectionRule -> status.equals(connectionRule.isActive()))
                   .collect(Collectors.toList());
       }

       return connectionRuleList;
    }

    public List<ConnectionRule> find(int networkParticipantId) {
        return connectionRuleMapper.getParticipantConnectionRule(networkParticipantId);
    }


    public Optional<ConnectionRule> findByRuleId(String ruleId) {
        return Optional.ofNullable(connectionRuleMapper.getConnectionRuleById(ruleId));
    }

    @Transactional
    public ConnectionRule add(ConnectionRule connectionRuleToSave) {
        String newRuleId = UUID.randomUUID().toString();
        connectionRuleToSave.setRuleId(newRuleId);
        connectionRuleMapper.insertConnectionRule(connectionRuleToSave);

        if(connectionRuleToSave.getFields() != null && !connectionRuleToSave.getFields().isEmpty()) {
            connectionRuleMapper.insertConnectionRuleDataFields(connectionRuleToSave);
        }

        if(connectionRuleToSave.getCountriesWhereRulesApplied() != null && !connectionRuleToSave.getCountriesWhereRulesApplied().isEmpty()) {
            connectionRuleMapper.insertConnectionRuleCountries(connectionRuleToSave);
        }

        return connectionRuleMapper.getConnectionRuleById(newRuleId);
    }

    @Transactional
    public ConnectionRule update(ConnectionRule connectionRule) {
        connectionRuleMapper.updateConnectionRule(connectionRule);

        // delete existing Countries & Datafields
        connectionRuleMapper.deleteConnectionRuleCountry(connectionRule.getRuleId());
        connectionRuleMapper.deleteConnectionRuleDataField(connectionRule.getRuleId());

        // insert new countries and datafields
        connectionRuleMapper.insertConnectionRuleCountries(connectionRule);
        connectionRuleMapper.insertConnectionRuleDataFields(connectionRule);

        return connectionRuleMapper.getConnectionRuleById(connectionRule.getRuleId());
    }

    public List<ConnectionRuleCountry> getConnectionRuleCountriesForParticipant(int networkParticipantId) {
        return connectionRuleMapper.getConnectionRuleCountriesForParticipant(networkParticipantId);
    }

    public void deleteCustomFieldFromConnectionRule(String connectionRuleId, Integer customFieldId) {
        connectionRuleMapper.deleteCustomFieldFromConnectionRule(connectionRuleId, customFieldId);
    }

    @Transactional
    public void deleteConnectionRule(String connectionRuleId) {
        connectionRuleMapper.deleteDataFieldsForConnectionRule(connectionRuleId);
        connectionRuleMapper.deleteRuleCountryForConnectionRule(connectionRuleId);
        connectionRuleMapper.deleteConnectionRule(connectionRuleId);
    }
}

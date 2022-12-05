package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleInttraMapper;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ConnectionRuleInttraDao {

    private ConnectionRuleInttraMapper inttraMapper;

    @Inject
    public ConnectionRuleInttraDao(ConnectionRuleInttraMapper connectionRuleInttraMapper) {
        this.inttraMapper = connectionRuleInttraMapper;
    }

    public String getConnectionRuleStatusValue(Integer carrierInttraCompanyId) {
        return inttraMapper.getConnectionRuleStatusValue(carrierInttraCompanyId);
    }

    public List<String> getConnectionRulesExcludedCountryCodes(Integer carrierInttraCompanyId) {
        return inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    public List<ConnectionRule> getConnectionRules(Integer carrierInttraCompanyId) {
        return inttraMapper.getConnectionRules(carrierInttraCompanyId);
    }

    public List<InttraData> getConnectionRuleStaticDataList(int ruleId) {
        return inttraMapper.getInttraStaticDataList(ruleId);
    }
}

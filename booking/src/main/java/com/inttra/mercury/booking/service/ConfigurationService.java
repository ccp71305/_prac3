package com.inttra.mercury.booking.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.dao.CarrierRuleDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.CarrierRule;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;

public class ConfigurationService {
	
	private static final Logger logger = LoggerFactory.getLogger(ConfigurationService.class);
	
	private NetworkParticipantServiceClient networkParticipantServiceClient;
	
	private CarrierRuleDao carrierRuleDao;

	private ValidationPlanFactory validationPlanFactory;
	
	@Inject
	public ConfigurationService(NetworkParticipantServiceClient networkParticipantServiceClient,
			CarrierRuleDao carrierRuleDao,
			ValidationPlanFactory validationPlanFactory) {
		this.networkParticipantServiceClient = networkParticipantServiceClient;
		this.carrierRuleDao = carrierRuleDao;
		this.validationPlanFactory = validationPlanFactory;
	}
	
	public Set<String> getOptionalValidationRuleNames() {
		return validationPlanFactory.getOptionalValidationRuleNames();
	}
	
	public List<CarrierRule> getCarrierRules(String carrierId) {
		return carrierRuleDao.findByCarrierId(carrierId);
	}
	
    Audit newAudit(InttraPrincipal actor, OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedBy(actor.getName());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedBy(actor.getName());
        a.setLastModifiedDateUtc(now.toLocalDate());
        return a;
    }

    public CarrierRule createCarrierRule(InttraPrincipal actor, String carrierId, String ruleName) {

    	NetworkParticipant carrier = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(carrierId);
    	if (carrier == null) {
    		throw new IllegalArgumentException(String.format("No such carrier %s", carrierId));
    	}

    	if (!getOptionalValidationRuleNames().contains(ruleName)) {
    		throw new IllegalArgumentException(String.format("No such rule %s", ruleName));
    	}

    	CarrierRule configured = new CarrierRule(carrierId, ruleName);

    	Audit audit = newAudit(actor, OffsetDateTime.now());

    	configured.setAudit(audit);

    	carrierRuleDao.save(configured);

    	logger.info(String.format("Configured rule %s for carrier %s", ruleName, carrierId, configured.getRuleId()));
    	
    	return configured;

	}
    
    public void deleteCarrierRule(InttraPrincipal actor, String carrierId, String ruleId) {
    	
    	CarrierRule configured = carrierRuleDao.findByCarrierIdAndRuleId(carrierId, ruleId);
    	if (configured == null) {
    		throw new IllegalArgumentException(String.format("No rule %s configued for carrier %s", ruleId, carrierId));
    	}
    	
    	carrierRuleDao.delete(configured);
    	
    	logger.info(String.format("Deleted rule %s for carrier %s", configured.getRuleName(), carrierId, configured.getRuleId()));

    }
	
}

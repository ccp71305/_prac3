package com.inttra.mercury.booking.carrierrule.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.persistence.CarrierRuleDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ConfigurationService {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationService.class);

    private NetworkParticipantService networkParticipantService;

    private GeographyService geographyService;

    private CarrierRuleDao carrierRuleDao;

    private ValidationPlanFactory validationPlanFactory;

    @Inject
    public ConfigurationService(
        NetworkParticipantServiceImpl networkParticipantService,
        GeographyService geographyService,
        CarrierRuleDao carrierRuleDao,
        ValidationPlanFactory validationPlanFactory) {

        this.networkParticipantService = networkParticipantService;
        this.geographyService = geographyService;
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

    public CarrierRule createCarrierRule(InttraPrincipal actor, String carrierId, String ruleName, List<Condition> conditions) {

        Optional<NetworkParticipant> carrier = networkParticipantService.getByInttraCompanyId(carrierId);
        if (!carrier.isPresent()) {
            throw new IllegalArgumentException(String.format("No such carrier %s", carrierId));
        }

        if (!getOptionalValidationRuleNames().contains(ruleName)) {
            throw new IllegalArgumentException(String.format("No such rule %s", ruleName));
        }

        if (conditions != null) {
            conditions.forEach(this::validateCondition);
        }

        CarrierRule configured = new CarrierRule(carrierId, ruleName, conditions);

        List<CarrierRule> all = carrierRuleDao.findByCarrierId(carrierId);

        List<CarrierRule> dups = all
            .stream()
            .filter(x -> eq(x::getRuleName, configured::getRuleName) && eq(x::getConditions, configured::getConditions))
            .collect(Collectors.toList());

        if (dups.size() != 0) {
            throw new IllegalArgumentException(String.format("Duplicate of rule %s for carrier %s", dups.get(0).getRuleId(), configured.getCarrierId()));
        }

        Audit audit = newAudit(actor, OffsetDateTime.now());
        configured.setAudit(audit);
        carrierRuleDao.save(configured);

        logger.info(String.format("Configured rule %s for carrier %s", ruleName, carrierId, configured.getRuleId()));

        return configured;

    }

    void validateCondition(Condition ruleCondition) {
        Set<String> values = ruleCondition.getValues();
        if (values != null && values.size() > 0) {
            Consumer<String> f;
            switch (ruleCondition.getTarget()) {
                case BOOKER_COMPANY_ID:
                    f = x -> networkParticipantService.getByInttraCompanyId(x)
                        .orElseThrow(() -> new IllegalArgumentException(String.format("No such booker %s", x)));
                    break;
                case PLACE_OF_RECEIPT_COUNTRY_ID:
                    f = x -> geographyService.getCountryById(Integer.parseInt(x))
                        .orElseThrow(() -> new IllegalArgumentException(String.format("No such country %s", x)));
                    break;
                case PLACE_OF_RECEIPT_LOCATION_ID:
                    f = x -> geographyService.getGeographyById(Integer.parseInt(x))
                        .orElseThrow(() -> new IllegalArgumentException(String.format("No such location %s", x)));
                    break;
                case CHANNEL:
                    f = x -> Optional.ofNullable(Channel.valueOf(x))
                        .orElseThrow(() -> new IllegalArgumentException(String.format("No such channel %s", x)));
                    break;
                default:
                    throw new IllegalArgumentException(String.format("Unknown rule target %s", ruleCondition.getTarget()));
            }
            values.forEach(value -> f.accept(value));
        } else {
            throw new IllegalArgumentException("No values specified for rule");
        }
    }

    public void deleteCarrierRule(InttraPrincipal actor, String carrierId, String ruleId) {
        DynamoHashAndSortKey<String, String> id = CarrierRule.builder()
            .carrierId(carrierId)
            .ruleId(ruleId)
            .build();
        CarrierRule carrierRule = carrierRuleDao.findOne(id)
            .orElseThrow(() -> new IllegalArgumentException(String.format("No rule %s configued for carrier %s", ruleId, carrierId)));

        carrierRuleDao.delete(carrierRule);
        logger.info("Deleted rule {} for carrier {} and rule Id {}", carrierRule.getRuleName(), carrierId, carrierRule.getRuleId());
    }

    private boolean eq(Supplier<Object> f1, Supplier<Object> f2) {
        return f1 != null && f2 != null && eq(f1.get(), f2.get());
    }

    private boolean eq(Object o1, Object o2) {
        return o1 != null && o2 != null && o1.equals(o2);
    }

}

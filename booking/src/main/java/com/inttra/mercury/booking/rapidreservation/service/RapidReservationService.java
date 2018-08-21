package com.inttra.mercury.booking.rapidreservation.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservationConfiguration;
import com.inttra.mercury.booking.rapidreservation.model.RuleType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
public class RapidReservationService {

    private RapidReservationDao rapidReservationDao;
    private static final String LAST_UPD_CONFIG_ID_FORMAT = "%s_%s";

    @Inject
    public RapidReservationService(RapidReservationDao rapidReservationDao) {
        this.rapidReservationDao = rapidReservationDao;
    }

    public RapidReservationConfiguration createOrUpdateRapidReservationConfiguration(InttraPrincipal actor,
                                                                                     RapidReservationConfiguration requestConfiguration) {
        // Add RangeID
        assignRangeId(requestConfiguration.getRange1());
        assignRangeId(requestConfiguration.getRange2());

        // Validate Ranges
        validateRangeList(Arrays.asList(requestConfiguration.getRange1(), requestConfiguration.getRange2())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));

        requestConfiguration.setAudit(new Audit(actor));
        return rapidReservationDao.save(requestConfiguration);
    }

    public RapidReservationConfiguration addOrUpdateRange(InttraPrincipal actor , String carrierId, String configId,  Range range) {
        // Add RangeId
        assignRangeId(range);

        // Validation Range
        validateRangeList(Arrays.asList(range));

        RapidReservationConfiguration rrConfig = rapidReservationDao.findByCarrierIdConfigId(carrierId, configId).orElse(null);
        if(rrConfig == null) {
            throw  new IllegalArgumentException(String.format("Rapid reservation not found for carrierId: %s ; configId: %s", carrierId, configId));
        }
        else{
            // check if the Range exists
            if(rrConfig.getRange1().getRangeId().equals(range.getRangeId())) {
                rrConfig.setRange1(range);
            }
            else if(rrConfig.getRange2().getRangeId().equals(range.getRangeId())) {
                rrConfig.setRange2(range);
            }
            else {
                rrConfig.setRange1(rrConfig.getRange2());
                rrConfig.setRange2(range);
            }

            if(rrConfig.getAudit() != null) {
                rrConfig.getAudit().setLastModifiedBy(actor.getName());
                rrConfig.getAudit().setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            }
            return rapidReservationDao.save(rrConfig);
        }

    }


    public List<RapidReservationConfiguration> getRapidReservationConfigurationsForCarrier(String carrierId) {
        return rapidReservationDao.findByCarrierId(carrierId);
    }

    public void deleteRapidReservationConfigurationsForCarrier(String carrierId, String configId) {
        rapidReservationDao.delete(RapidReservationConfiguration.builder()
            .carrierId(carrierId).configId(configId).build());
    }

    public String getCarrierReferenceNumber(String carrierId, String bookerId, Geography placeOfReceipt) {
        String nextCarrierReferenceNumber = "";

        // Master List for Carrier
        List<RapidReservationConfiguration> rrConfigurationMasterList = rapidReservationDao.findByCarrierId(carrierId);

        // Configurations with Conditions
        List<RapidReservationConfiguration> rrConfigWithConditionsList = rrConfigurationMasterList.stream()
                .filter(Objects::nonNull).filter(rrc -> rrc.hasConditions() && rrc.hasRange()).collect(Collectors.toList());

        // Configuration with no condition or restriction -- Open List.
        RapidReservationConfiguration rrConfigWithNoConditions = rrConfigurationMasterList.stream().filter(Objects::nonNull)
                .filter(rrc -> !rrc.hasConditions() && rrc.hasRange()).findFirst().orElse(null);

        Map<RuleType, String> conditionValueMap = getRuleTypeValueMap(bookerId, placeOfReceipt);
        for (RapidReservationConfiguration rrConfig : rrConfigWithConditionsList) {
            // Evaluate Conditions.
            boolean rrConditionStatus = rrConfig.getConditionList().stream().filter(Objects::nonNull)
                    .map(condition -> condition.evaluateCondition(conditionValueMap))
                    .reduce((statusX, statusY) -> statusX && statusY).orElse(false);

            if (rrConditionStatus) {
                // Condition satisfied. get Next Number and persist the new number.
                nextCarrierReferenceNumber = getNextNumber(carrierId, rrConfig);
                break;
            }
        }

        // fetch from the Open list
        if(Strings.isNullOrEmpty(nextCarrierReferenceNumber) && rrConfigWithNoConditions != null) {
            nextCarrierReferenceNumber = getNextNumber(carrierId, rrConfigWithNoConditions);
        }

        return nextCarrierReferenceNumber;
    }

    private String getNextNumber(String carrierId, RapidReservationConfiguration rrConfig) {
        String nextCarrierReferenceNumber = "";
        String nextNumber = persistAndFetchNextNumber(carrierId, rrConfig.getRange1());
        if (Strings.isNullOrEmpty(nextNumber)) {
            nextNumber = persistAndFetchNextNumber(carrierId, rrConfig.getRange2());
        }

        if (!Strings.isNullOrEmpty(nextNumber)) {
            nextCarrierReferenceNumber = supplimentNextNumber(nextNumber, rrConfig);
        }
        return nextCarrierReferenceNumber;
    }

    private String persistAndFetchNextNumber(String carrierId, Range range){
        Long nextCarrierRefNumber = null;
        if(range != null) {
            String configID = String.format(LAST_UPD_CONFIG_ID_FORMAT, RapidReservationConfiguration.LAST_UPD_CONFIGID_PREFIX , range.getRangeId());
            RapidReservationConfiguration rrConfigLastUpdated = rapidReservationDao.findByCarrierIdConfigId(carrierId, configID).orElse(null);

            if(rrConfigLastUpdated == null) {
                // New Entry
                rrConfigLastUpdated =  RapidReservationConfiguration.builder().carrierId(carrierId)
                    .configId(configID).lastUsedValue(range.getStartingValue()).build();
                nextCarrierRefNumber = range.getStartingValue();
                rapidReservationDao.save(rrConfigLastUpdated);
            }
            else{
                // Existing entry
                Long tempNumber = rrConfigLastUpdated.getLastUsedValue() + 1;
                if(isNumberInRange(tempNumber, range)) {
                    nextCarrierRefNumber = tempNumber;
                    rrConfigLastUpdated.setLastUsedValue(nextCarrierRefNumber);
                    rapidReservationDao.save(rrConfigLastUpdated);
                }
            }
        }
        return nextCarrierRefNumber == null ? "" : nextCarrierRefNumber.toString();

    }

    private void validateRangeList(List<Range> rangeList) {
        rangeList.forEach(range -> {
            if(range.getStartingValue() < 0) {
                throw new IllegalArgumentException(String.format("Starting value '%s' for range cannot be less than 0", range.getStartingValue().toString()));
            }

            if(range.getStartingValue() >= range.getEndingValue()) {
                throw new IllegalArgumentException(String.format("Starting value '%s' for range cannot be greater than or equal to ending value '%s'",
                    range.getStartingValue().toString(), range.getEndingValue().toString()));
            }

            boolean replenishInRange = range.getStartingValue() <= range.getReplenishAt()  && range.getReplenishAt() <= range.getEndingValue();
            if(!replenishInRange) {
                throw new IllegalArgumentException(String.format("Replenish value is not invalid"));
            }
        });

        Map<String, Long> groupedRangeValueMap = rangeList.stream().map(range -> range.getStartingValue().toString() + "_" + range.getEndingValue().toString())
            .collect(groupingBy(Function.identity(), Collectors.counting()));
        if(groupedRangeValueMap.values().stream().anyMatch(x -> x > 1)){
            throw new IllegalArgumentException("Duplicate range found.");
        }
    }

    private Map<RuleType, String> getRuleTypeValueMap(String bookerId, Geography placeOfReceipt) {
        Map<RuleType, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_UNLOC, placeOfReceipt.getUnLocode()); // PlaceOfReceipt UNLOC
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_COUNTRY_CODE , placeOfReceipt.getCountryCode()); // placeofReceopt CountryCode
        conditionValueMap.put(RuleType.BOOKERS_INTTRACOMPANYID, bookerId);// booker Id
        return conditionValueMap;
    }

    private String supplimentNextNumber(String nextNumber, RapidReservationConfiguration rrConfig) {
        return String.join("",Arrays.asList(rrConfig.getPrefix(), nextNumber, rrConfig.getSuffix())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));
    }

    private void assignRangeId(Range range) {
        if(range != null && Strings.isNullOrEmpty(range.getRangeId())) {
            range.setRangeId(UUID.randomUUID().toString());
        }
    }

    private boolean isNumberInRange(Long number, Range range) {
        return range.getStartingValue() <= number && number <= range.getEndingValue();
    }

}

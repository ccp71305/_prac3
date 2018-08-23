package com.inttra.mercury.booking.rapidreservation.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.RuleType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
public class RapidReservationService {

    private RapidReservationDao rapidReservationDao;

    @Inject
    public RapidReservationService(RapidReservationDao rapidReservationDao) {
        this.rapidReservationDao = rapidReservationDao;
    }

    public RapidReservation createOrUpdateRapidReservation(InttraPrincipal actor, RapidReservation requestConfiguration) {
        // Validate Ranges
        validateRangeList(Arrays.asList(requestConfiguration.getRange1(), requestConfiguration.getRange2())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));
        requestConfiguration.setAudit(new Audit(actor));
        return rapidReservationDao.save(requestConfiguration);
    }

    public RapidReservation addRange(InttraPrincipal actor, String inttraCompanyId, String name, Range range) {
        // Validation Range
        validateRangeList(Arrays.asList(range));
        RapidReservation rrConfig = rapidReservationDao.findByInttraCompanyId_Name(inttraCompanyId, name).orElse(null);
        if(rrConfig == null) {
            throw  new IllegalArgumentException(String.format("Rapid reservation not found for inttraCompanyId: %s ; name: %s", inttraCompanyId, name));
        }
        else {
            rrConfig.setRange1(rrConfig.getRange2());
            rrConfig.setRange2(range);

            if(rrConfig.getAudit() != null) {
                rrConfig.getAudit().setLastModifiedBy(actor.getName());
                rrConfig.getAudit().setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            }
            return rapidReservationDao.save(rrConfig, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES);
        }
    }


    public List<RapidReservation> getRapidReservationForInttraCompanyId(String inttraCompanyId, String name) {
        if(!Strings.isNullOrEmpty(name)) {
           Optional<RapidReservation> rapidReservation = rapidReservationDao.findByInttraCompanyId_Name(inttraCompanyId, name);
           if (rapidReservation.isPresent()) {
               return Arrays.asList(rapidReservation.get());
           }
           else {
              return Collections.emptyList();
           }
        }
        return rapidReservationDao.findByInttraCompanyId(inttraCompanyId);
    }

    public void deleteRapidReservation(String inttraCompanyId, String name) {
        rapidReservationDao.delete(RapidReservation.builder().inttraCompanyId(inttraCompanyId).name(name).build());
    }

    public String getCarrierReferenceNumber(String carrierId, String bookerId, Geography placeOfReceipt) {
        String nextCarrierReferenceNumber = "";
        // Master List for Carrier
        List<RapidReservation> rrMasterList = rapidReservationDao.findByInttraCompanyId(carrierId);

        // Configurations with Conditions
        List<RapidReservation> rrWithConditionsList = rrMasterList.stream()
                .filter(Objects::nonNull).filter(rrc -> rrc.hasConditions() && rrc.hasRange()).collect(Collectors.toList());

        // Configuration with no condition or restriction -- Open List.
        RapidReservation rrWithNoConditions = rrMasterList.stream().filter(Objects::nonNull)
                .filter(rrc -> !rrc.hasConditions() && rrc.hasRange()).findFirst().orElse(null);

        Map<RuleType, String> conditionValueMap = getRuleTypeValueMap(bookerId, placeOfReceipt);
        for (RapidReservation rapidReservation : rrWithConditionsList) {
            // Evaluate Conditions.
            boolean rrConditionStatus = rapidReservation.getConditionList().stream().filter(Objects::nonNull)
                    .map(condition -> condition.evaluateCondition(conditionValueMap))
                    .reduce((statusX, statusY) -> statusX && statusY).orElse(false);

            if (rrConditionStatus) {
                // Condition satisfied. get Next Number and persist the new number.
                nextCarrierReferenceNumber = getNextCarrierReferenceNumber(rapidReservation);
                break;
            }
        }

        // fetch from the Open list
        if(Strings.isNullOrEmpty(nextCarrierReferenceNumber) && rrWithNoConditions != null) {
            nextCarrierReferenceNumber = getNextCarrierReferenceNumber(rrWithNoConditions);
        }

        return nextCarrierReferenceNumber;
    }

    private String getNextCarrierReferenceNumber(RapidReservation rapidReservation) {
        String nextCarrierReferenceNumber = "";
        Long nextNumber = getNextNumber(rapidReservation.getRange1(), rapidReservation.getLastUsedValue());
        if (nextNumber == null) {
            nextNumber = getNextNumber(rapidReservation.getRange2(), rapidReservation.getLastUsedValue());
        }

        if(nextNumber != null) {
            RapidReservation updateReservationList = RapidReservation.builder()
                .inttraCompanyId(rapidReservation.getInttraCompanyId())
                .version(rapidReservation.getVersion())
                .lastUsedValue(nextNumber)
                .build();
            rapidReservationDao.save(updateReservationList, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES);
            nextCarrierReferenceNumber = supplementNextNumber(nextNumber, rapidReservation);
        }
        return nextCarrierReferenceNumber;
    }

    private Long getNextNumber(Range range, Long lastUsedValue){
        if(range != null) {
            Long nextNumber = lastUsedValue + 1;
            // check if number is in range
            if(range.getStartingValue() <= lastUsedValue && lastUsedValue <= range.getEndingValue()) {
                return nextNumber;
            }
        }
        return null;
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
                throw new IllegalArgumentException(String.format("Replenish value is not valid"));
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

    private String supplementNextNumber(Long nextNumber, RapidReservation rrConfig) {
        return String.join("", Arrays.asList(rrConfig.getPrefix(), nextNumber.toString(), rrConfig.getSuffix())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));
    }
}

package com.inttra.mercury.booking.rapidreservation.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.SaveBehavior;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.RuleType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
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
        // Validate Rangese
        validateRangeList(Arrays.asList(requestConfiguration.getRange1(), requestConfiguration.getRange2())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));

        // check for existing range.
        List<RapidReservation> existingList = getRapidReservationForInttraCompanyId(requestConfiguration.getInttraCompanyId(), null);
        if (existingList != null && !existingList.isEmpty()) {
            // check for deplicates.
            existingList.forEach(existingRR -> {
                if (existingRR.getName().equals(requestConfiguration.getName())) {
                    throw new IllegalArgumentException("Rapid reservation name needs to be unique for a given carrier.");
                }

                String existingPattern = String.format("%s_%s", Strings.nullToEmpty(existingRR.getPrefix()), Strings.nullToEmpty(existingRR.getSuffix()));
                String requestPattern = String.format("%s_%s", Strings.nullToEmpty(requestConfiguration.getPrefix()), Strings.nullToEmpty(requestConfiguration.getSuffix()));
                Map<String, Long> groupedRangeValue = Arrays.asList(existingRR.getRange1(), existingRR.getRange2(), requestConfiguration.getRange1(), requestConfiguration.getRange2())
                    .stream().filter(Objects::nonNull).map(range -> range.getStartingValue().toString() + "_" + range.getEndingValue().toString())
                    .collect(groupingBy(Function.identity(), Collectors.counting()));
                if (existingPattern.equals(requestPattern) && groupedRangeValue.values().stream().anyMatch(x -> x > 1)) {
                    throw new IllegalArgumentException("Range already present in the system.");
                }
            });
        }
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

    public void deleteRapidReservation(String inttraCompanyId, String name) throws DBRecordNotFoundException {
        List<RapidReservation> rapidReservationList = getRapidReservationForInttraCompanyId(inttraCompanyId, name);
        if(rapidReservationList == null || rapidReservationList.isEmpty()) {
            throw new DBRecordNotFoundException("No Rapid reservation entity exists with the given id!");
        }
        rapidReservationDao.delete(rapidReservationList);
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
        Long nextNumber = null;
        if (rapidReservation.getLastUsedValue() == null) {
            if (rapidReservation.getRange1() != null) {
                nextNumber = rapidReservation.getRange1().getStartingValue();
            }
            else if (rapidReservation.getRange2() != null) {
                nextNumber = rapidReservation.getRange2().getStartingValue();
            }
        }
        else {
            // check for Range 1
            if (isNumberInRange(rapidReservation.getLastUsedValue(), rapidReservation.getRange1())) {
                // Last used number was in Range1
                if (isNumberInRange(rapidReservation.getLastUsedValue() + 1, rapidReservation.getRange1())) {
                    nextNumber = rapidReservation.getLastUsedValue() + 1;
                }
                else {
                    nextNumber = rapidReservation.getRange2() != null ? rapidReservation.getRange2().getStartingValue() : null;
                }
            }
            else if (isNumberInRange(rapidReservation.getLastUsedValue(), rapidReservation.getRange2())) {
                // Last used number was in Range 2
                if(isNumberInRange(rapidReservation.getLastUsedValue() + 1, rapidReservation.getRange2())) {
                    nextNumber = rapidReservation.getLastUsedValue() + 1;
                }
            }
        }

        if(nextNumber != null) {
            RapidReservation updateReservationList = RapidReservation.builder()
                .inttraCompanyId(rapidReservation.getInttraCompanyId())
                .name(rapidReservation.getName())
                .version(rapidReservation.getVersion()).lastUsedValue(nextNumber).build();
            rapidReservationDao.save(updateReservationList, SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES);
            nextCarrierReferenceNumber = supplementNextNumber(nextNumber, rapidReservation);
        }
        return nextCarrierReferenceNumber;
    }

    private Long getNextNumber(Range range, Long lastUsedValue){
        if(range != null) {
            Long nextNumber = lastUsedValue == null ? range.getStartingValue() : lastUsedValue + 1;
            // check if number is in range
            if(range.getStartingValue() <= nextNumber && nextNumber <= range.getEndingValue()) {
                return nextNumber;
            }
        }
        return null;
    }

    private boolean isNumberInRange(Long number, Range range) {
        return range.getStartingValue() <= number && number <= range.getEndingValue();
    }

    private void validateRangeList(List<Range> rangeList) {
        rangeList.forEach(range -> {
            if(range.getStartingValue() == null || range.getEndingValue() == null || range.getReplenishAt() == null) {
                throw new IllegalArgumentException("Range values cannot be null.");
            }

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

        if(rangeList == null || rangeList.isEmpty()) {
            throw new IllegalArgumentException(String.format("Atleast one range should be provided"));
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

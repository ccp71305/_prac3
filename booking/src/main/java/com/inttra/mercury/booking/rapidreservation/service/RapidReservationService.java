package com.inttra.mercury.booking.rapidreservation.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.SaveBehavior;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.SubscriptionConditionEvaluator;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.RuleType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class RapidReservationService {

    private RapidReservationDao rapidReservationDao;
    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;
    private final EventLogger eventLogger;
    private final SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    
    private final String RR_TX_TRACKING_COMP_SUFFIX = "-rapidreservation-alert";


    private static int MAX_RETRY_COUNT = 5;


    @Inject
    public RapidReservationService(RapidReservationDao rapidReservationDao, 
                                   GeographyService geographyService, 
                                   NetworkParticipantService networkParticipantService,
                                   EventLogger eventLogger,
                                   SubscriptionConditionEvaluator subscriptionConditionEvaluator) {
        this.rapidReservationDao = rapidReservationDao;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.eventLogger = eventLogger;
        this.subscriptionConditionEvaluator = subscriptionConditionEvaluator;
    }

    public RapidReservation createOrUpdateRapidReservation(InttraPrincipal actor, RapidReservation requestConfiguration) {
        validateRapidReservation(requestConfiguration);
        requestConfiguration.setAudit(new Audit(actor));
        return rapidReservationDao.save(requestConfiguration, SaveBehavior.CLOBBER);
    }

    public RapidReservation addRange(InttraPrincipal actor, String inttraCompanyId, String name, Range range) {
        RapidReservation rrConfig = rapidReservationDao.findByInttraCompanyId_Name(inttraCompanyId, name).orElse(null);
        if(rrConfig == null) {
            throw  new IllegalArgumentException(String.format("Rapid reservation not found for inttraCompanyId: %s ; name: %s", inttraCompanyId, name));
        }
        else {
            if(rrConfig.getRange2() == null) {
                rrConfig.setRange2(range);
            }
            else {
                rrConfig.setRange1(rrConfig.getRange2());
                rrConfig.setRange2(range);

                // if the number is not in Range1 (Previously Range2), reset it null.
                if(rrConfig.getLastUsedValue() != null && !isNumberInRange(rrConfig.getLastUsedValue(), rrConfig.getRange1())) {
                    rrConfig.setLastUsedValue(null);
                }
            }

            // Validate RR
            validateRapidReservation(rrConfig);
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

    private List<RapidReservation> getRapidReservations(String inttraCompanyId) {
        if(Strings.isNullOrEmpty(inttraCompanyId)) {
            return Collections.emptyList();
        }
        List<RapidReservation> rapidReservationList = rapidReservationDao.findByInttraCompanyId(inttraCompanyId);
        return rapidReservationList != null ? rapidReservationList : Collections.emptyList();
    }


    public Optional<RapidReservation> getEligibleRapidReservationSeries(EnrichedAttributes enrichedAttributes) {
        String carrierId = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Carrier)).map(TransactionParty::getPartyId).orElse("");

        // Master list.
        List<RapidReservation> rapidReservationList = getRapidReservations(carrierId);

        if(rapidReservationList.isEmpty()) {
            return Optional.empty();
        }
        else {

            // Configurations with Conditions
            List<RapidReservation> rrListWithConditions = rapidReservationList.stream()
                    .filter(Objects::nonNull).filter(rrc -> rrc.hasConditions() && rrc.hasRange()).collect(Collectors.toList());

            if(!rrListWithConditions.isEmpty()) {

                Map<RuleType, String> conditionValueMap = getConditionValues(enrichedAttributes);
                for (RapidReservation rapidReservation : rrListWithConditions) {
                    // Evaluate Conditions.
                    boolean rrConditionStatus = rapidReservation.getConditionList().stream().filter(Objects::nonNull)
                            .map(condition -> condition.evaluateCondition(conditionValueMap))
                            .reduce((statusX, statusY) -> statusX && statusY).orElse(false);

                    if (rrConditionStatus) {
                        return Optional.of(rapidReservation);
                    }
                }
            }

            // Configuration with no condition or restriction -- Open List. Only one Open list is allowed
            return rapidReservationList.stream().filter(Objects::nonNull)
                    .filter(rrc -> !rrc.hasConditions() && rrc.hasRange()).findFirst();
        }
    }


    private Map<RuleType, String> getConditionValues(EnrichedAttributes enrichedAttributes) {
        TransactionParty booker = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Booker)).orElse(null);
        Geography placeOfReceipt = null;
        if (enrichedAttributes.getTransactionLocationInfoList() != null && !enrichedAttributes.getTransactionLocationInfoList().isEmpty()) {
            placeOfReceipt = enrichedAttributes.getTransactionLocationInfoList().stream().filter(Objects::nonNull)
                    .filter(locationAdditionalInfo -> LocationType.PlaceOfReceipt.equals(locationAdditionalInfo.getLocationType()))
                    .map(LocationAdditionalInfo::getGeography).findFirst().orElse(null);
        }
        Geography bookersLocation = getPartyLocation(booker);
        String bookerLocationCountryCode;
        if (bookersLocation != null) {
            bookerLocationCountryCode = getCountryCode(bookersLocation);
        }else {
            // geolocation is invalid, fetch by country code
            Country bookersCountry = getCountryForBooker(booker);
            bookerLocationCountryCode = subscriptionConditionEvaluator.getCountryCodeFromCountry(bookersCountry);
        }

        Map<RuleType, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_UNLOC, getUnlocCode(placeOfReceipt)); // PlaceOfReceipt UNLOC
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_COUNTRY_CODE , getCountryCode(placeOfReceipt)); // placeofReceopt CountryCode
        conditionValueMap.put(RuleType.BOOKERS_INTTRACOMPANYID, booker != null ? booker.getPartyId() : "");// booker Id
        conditionValueMap.put(RuleType.BOOKERS_LOCATION_UNLOC, getUnlocCode(bookersLocation)); // Bookers Location UNLOC 
        conditionValueMap.put(RuleType.BOOKERS_LOCATION_COUNTRY_CODE, bookerLocationCountryCode != null ? bookerLocationCountryCode : ""); // Bookers Location by Country Code
        return conditionValueMap;
    }

    public String getRapidReservationNumber(RapidReservation rapidReservation) {

        int attempt = 1;
        boolean retry = false;
        do {

            retry = false;
            try {
                return getNextRapidReservationNumber(rapidReservation);
            }
            catch (ConditionalCheckFailedException cce) {
                log.warn("ConditionalCheckFailedException Occured during RR: Attempt: " + attempt);
                retry = true;
            }
            attempt++;
        }
        while (retry && attempt <= MAX_RETRY_COUNT);

        return null;
    }

    private String getNextRapidReservationNumber(RapidReservation sourceRapidReservation) {

        String rrNumber = null;
        if (sourceRapidReservation == null) {
            return rrNumber;
        }

        RapidReservation rrFromDB = rapidReservationDao.findByInttraCompanyId_Name(sourceRapidReservation.getInttraCompanyId(), sourceRapidReservation.getName())
                .orElse(null);
        if(rrFromDB == null) {
            return rrNumber;
        }

        Long nextNumber = null;
		Long lastUsedValue = rrFromDB.getLastUsedValue();
		Range range1 = rrFromDB.getRange1();
		Range range2 = rrFromDB.getRange2();
		String groupName = rrFromDB.getName();
		if (lastUsedValue == null) {
            if (range1 != null) {
                nextNumber = range1.getStartingValue();
            }
            else if (range2 != null) {
                nextNumber = range2.getStartingValue();
            }
        }
        else {
            // check for Range 1
            if (isNumberInRange(lastUsedValue, range1)) {
                // Last used number was in Range1
                if (isNumberInRange(lastUsedValue + 1, range1)) {
                    nextNumber = lastUsedValue + 1;
                }
                else {
                    nextNumber = range2 != null ? range2.getStartingValue() : null;
                }
                // if range2 is not available, check if Range1 is exhausting soon
                if (range2 == null) {
                    checkPercentConsumed(nextNumber, range1.getReplenishAt(), rrFromDB.getInttraCompanyId(), groupName);
                }
            }
            else if (isNumberInRange(lastUsedValue, range2)) {
                // Last used number was in Range 2
                if (isNumberInRange(lastUsedValue + 1, range2)) {
                    nextNumber = lastUsedValue + 1;
                    checkPercentConsumed(nextNumber, range2.getReplenishAt(), rrFromDB.getInttraCompanyId(), groupName);
                }
            }
            else {
            	// last used is in neither known range, fall back to range1 if present or range 2
                if (range1 != null) {
                    nextNumber = range1.getStartingValue();
                }
                else if (range2 != null) {
                    nextNumber = range2.getStartingValue();
                }
            }
        }

        if(nextNumber != null) {
            RapidReservation updatedRapidReservation = RapidReservation.builder()
                .inttraCompanyId(rrFromDB.getInttraCompanyId())
                .name(rrFromDB.getName())
                .version(rrFromDB.getVersion()).lastUsedValue(nextNumber).build();
            rapidReservationDao.updateRapidReservation(updatedRapidReservation);
            rrNumber = supplementNextNumber(nextNumber, rrFromDB);
        }
        return rrNumber;
    }

    private void checkPercentConsumed(Long nextNumber, Long replenishAt, String inttraCompanyId, String groupName) {
        
        if (nextNumber != null && replenishAt != null) {
            if (nextNumber.equals(replenishAt)) {
                logtoTxTrack(nextNumber, replenishAt, inttraCompanyId, groupName);
            }
        }
    }
    
    private void logtoTxTrack(Long nextNumber, Long replenishAt, String inttraCompanyId, String groupName){
        final MetaData metaData = eventLogger.logStartRootWorkflowEvent(true);
        
        Event rapidAlert = eventLogger.logStartRunEvent(metaData,RR_TX_TRACKING_COMP_SUFFIX);
        
        log.info(String.format("Rapid reservation numbers exhausting soon for: %s, group %s with last value used as %s", inttraCompanyId, groupName, nextNumber.toString()));
        
        Map<String, String> tokenAccumalator = calcTokens(nextNumber, replenishAt, inttraCompanyId, groupName);
        eventLogger.logCloseRunEvent(rapidAlert, metaData, true, tokenAccumalator);
    }
    
    private Map<String, String> calcTokens(Long nextNumber, Long replenishAt, String inttraCompanyId, String groupName){
        Map<String, String> tokens = new HashMap<>();
        tokens.put(EventGenerator.RR_ALERT_REPLENISH_AT, String.valueOf(replenishAt));
        tokens.put(EventGenerator.RR_ALERT_NEXT_NUMBER, String.valueOf(nextNumber));
        tokens.put(EventGenerator.RR_ALERT_INTTRA_COMPANY_ID, String.valueOf(inttraCompanyId));
        tokens.put(EventGenerator.RR_ALERT_GROUP_NAME, String.valueOf(groupName));
        return tokens;
    }

    private boolean isNumberInRange(Long number, Range range) {
        return range.getStartingValue() <= number && number <= range.getEndingValue();
    }

    private void validateRapidReservation(RapidReservation sourceRR) {

        validateRangeList(Arrays.asList(sourceRR.getRange1(), sourceRR.getRange2())
                .stream().filter(Objects::nonNull).collect(Collectors.toList()));

        // get for existing range.
        List<RapidReservation> existingList = getRapidReservationForInttraCompanyId(sourceRR.getInttraCompanyId(), null);
        String sourcePattern = String.format("%s_%s", Strings.nullToEmpty(sourceRR.getPrefix()), Strings.nullToEmpty(sourceRR.getSuffix()));
        if (existingList != null && !existingList.isEmpty()) {

            boolean create = !existingList.stream().anyMatch(rrConfig -> sourceRR.getName().equals(rrConfig.getName()));

            // Exclude current reservation for duplication check during update.
            existingList = create ? existingList : existingList.stream().filter(rr -> !rr.getName().equals(sourceRR.getName())).collect(Collectors.toList());

            // check for duplicates.
            existingList.forEach(existingRR -> {
                if (create && existingRR.getName().equals(sourceRR.getName())) {
                    throw new IllegalArgumentException("Rapid reservation name needs to be unique for a given carrier.");
                }

                String existingPattern = String.format("%s_%s", Strings.nullToEmpty(existingRR.getPrefix()), Strings.nullToEmpty(existingRR.getSuffix()));
                List<Range> rangeList =  Arrays.asList(existingRR.getRange1(), existingRR.getRange2(), sourceRR.getRange1(), sourceRR.getRange2());
                if (existingPattern.equals(sourcePattern) && rangeOverlapExists(rangeList)) {
                    throw new IllegalArgumentException("Range overlap exists.");
                }
            });
        }

        // Validate Padding params.
        if(!Strings.isNullOrEmpty(sourceRR.getPaddingCharacter()) && (sourceRR.getValueMaxLength() == null || sourceRR.getValueMaxLength() == 0)) {
            throw new IllegalArgumentException("Value max length cannot be null or zero(0) when padding character is provided.");
        }

        if(sourceRR.getValueMaxLength() != null && sourceRR.getValueMaxLength() > 0  && Strings.isNullOrEmpty(sourceRR.getPaddingCharacter())) {
            throw new IllegalArgumentException("Padding character should be provided when value max length is provided.");
        }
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

        if(rangeList == null || rangeList.isEmpty()) {
            throw new IllegalArgumentException(String.format("Atleast one range should be provided"));
        }

        if(rangeOverlapExists(rangeList)) {
            throw new IllegalArgumentException(String.format("Range overlap exists."));
        }
    }

    private String supplementNextNumber(Long nextNumber, RapidReservation rrConfig) {
        String tempNumberStr = nextNumber.toString();

        if(!Strings.isNullOrEmpty(rrConfig.getPaddingCharacter()) && rrConfig.getValueMaxLength() != null && rrConfig.getValueMaxLength() > 0) {
            int paddingSize = rrConfig.getValueMaxLength() - (Strings.nullToEmpty(rrConfig.getPrefix()).length() + Strings.nullToEmpty(rrConfig.getSuffix()).length());
            tempNumberStr = StringUtils.leftPad(nextNumber.toString(), paddingSize, rrConfig.getPaddingCharacter());
        }
        return String.join("", Arrays.asList(rrConfig.getPrefix(), tempNumberStr, rrConfig.getSuffix())
            .stream().filter(Objects::nonNull).collect(Collectors.toList()));
    }

    private boolean rangeOverlapExists(List<Range> rangeList) {
        List<Range> sortedRangeList = rangeList.stream().filter(Objects::nonNull)
            .sorted(Comparator.comparing(Range::getStartingValue)).collect(Collectors.toList());
        for (int i = 1; i < sortedRangeList.size(); i++) {
            if (sortedRangeList.get(i - 1).getEndingValue() >= sortedRangeList.get(i).getStartingValue()) {
               return true;
            }
        }
        return false;
    }


    private Geography getPartyLocation(TransactionParty party) {
        if(party != null && !Strings.isNullOrEmpty(party.getPartyId())) {
            NetworkParticipant networkParticipant = networkParticipantService.getByInttraCompanyId(party.getPartyId()).orElse(null);
            return subscriptionConditionEvaluator.getGeographyFromNetworkParticipant(networkParticipant);
        }
        return null;
    }
    
    private Country getCountryForBooker(TransactionParty party){
        if(party != null && !Strings.isNullOrEmpty(party.getPartyId())) {
            NetworkParticipant networkParticipant = networkParticipantService.getByInttraCompanyId(party.getPartyId()).orElse(null);
            Country country = subscriptionConditionEvaluator.getCountryFromNetworkParticipant(networkParticipant);
            if (country != null)
                    log.info("Country resolved for the Booker party {} is equal to {}", party.getPartyName(), country.getStandardName());
            return country;            
        }
        return null;
    }

    private String getCountryCodeFromGeography(Geography geography) {
        if(geography != null) {
            Country country = geographyService.getCountryById(geography.getCountryId()).orElse(null);
            if(country != null && country.getIdentifiers() != null) {
                return country.getIdentifiers().stream().filter(x -> CountryIdentifierType.ISOAlpha2.equals(x.getType()))
                    .map(CountryIdentifier::getValue).findFirst().orElse("");
            }
        }
        return "";
    }

    private String getUnlocCode(Geography geography) {
        return geography != null ? Strings.nullToEmpty(geography.getUnLocode()) : "";
    }

    private String getCountryCode(Geography geography) {
        return geography != null ? getCountryCodeFromGeography(geography) : "";
    }
}

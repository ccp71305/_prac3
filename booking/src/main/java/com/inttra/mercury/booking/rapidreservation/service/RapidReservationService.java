package com.inttra.mercury.booking.rapidreservation.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.SaveBehavior;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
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
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.RuleType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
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
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
public class RapidReservationService {

    private RapidReservationDao rapidReservationDao;
    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;


    @Inject
    public RapidReservationService(RapidReservationDao rapidReservationDao, GeographyService geographyService, NetworkParticipantService networkParticipantService) {
        this.rapidReservationDao = rapidReservationDao;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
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

    public String getCarrierReferenceNumber(EnrichedAttributes enrichedAttributes) {
        TransactionParty carrier = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Carrier)).orElse(null);
        TransactionParty booker = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Booker)).orElse(null);
        String carrierId = carrier != null ? carrier.getPartyId() : "";
        String bookerId = booker != null ? booker.getPartyId() : "";

        Geography placeOfReceipt = null;
        Geography bookersLocation = null;
        if (enrichedAttributes.getTransactionLocationInfoList() != null && !enrichedAttributes.getTransactionLocationInfoList().isEmpty()) {
            placeOfReceipt = enrichedAttributes.getTransactionLocationInfoList().stream().filter(Objects::nonNull)
                .filter(locationAdditionalInfo -> LocationType.PlaceOfReceipt.equals(locationAdditionalInfo.getLocationType()))
                .map(LocationAdditionalInfo::getGeography).findFirst().orElse(null);
        }
        bookersLocation = getPartyLocation(booker);

        String nextCarrierReferenceNumber = "";
        // Master List for Carrier
        List<RapidReservation> rrMasterList = rapidReservationDao.findByInttraCompanyId(carrierId);

        // Configurations with Conditions
        List<RapidReservation> rrWithConditionsList = rrMasterList.stream()
                .filter(Objects::nonNull).filter(rrc -> rrc.hasConditions() && rrc.hasRange()).collect(Collectors.toList());

        // Configuration with no condition or restriction -- Open List.
        RapidReservation rrWithNoConditions = rrMasterList.stream().filter(Objects::nonNull)
                .filter(rrc -> !rrc.hasConditions() && rrc.hasRange()).findFirst().orElse(null);

        Map<RuleType, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_UNLOC, getUnlocCode(placeOfReceipt)); // PlaceOfReceipt UNLOC
        conditionValueMap.put(RuleType.PLACE_OF_RECEIPT_COUNTRY_CODE , getCountryCode(placeOfReceipt)); // placeofReceopt CountryCode
        conditionValueMap.put(RuleType.BOOKERS_INTTRACOMPANYID, bookerId);// booker Id
        conditionValueMap.put(RuleType.BOOKERS_LOCATION_UNLOC, getUnlocCode(bookersLocation)); // Bookers Location
        conditionValueMap.put(RuleType.BOOKERS_LOCATION_COUNTRY_CODE, getCountryCode(bookersLocation));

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
		Long lastUsedValue = rapidReservation.getLastUsedValue();
		Range range1 = rapidReservation.getRange1();
		Range range2 = rapidReservation.getRange2();
		if (lastUsedValue == null) {
            if (range1 != null) {
                nextNumber = range1.getStartingValue();
                checkPercentConsumed(nextNumber, range1.getReplenishAt(), rapidReservation.getInttraCompanyId());
            }
            else if (range2 != null) {
                nextNumber = range2.getStartingValue();
                checkPercentConsumed(nextNumber, range2.getReplenishAt(), rapidReservation.getInttraCompanyId());
            }
        }
        else {
            // check for Range 1
            if (isNumberInRange(lastUsedValue, range1)) {
                // Last used number was in Range1
                if (isNumberInRange(lastUsedValue + 1, range1)) {
                    nextNumber = lastUsedValue + 1;
                    checkPercentConsumed(nextNumber, range1.getReplenishAt(), rapidReservation.getInttraCompanyId());
                }
                else {
                    nextNumber = range2 != null ? range2.getStartingValue() : null;
                    if (range2 != null) {
                        checkPercentConsumed(nextNumber, range2.getReplenishAt(), rapidReservation.getInttraCompanyId());
                    }
                }
            }
            else if (isNumberInRange(lastUsedValue, range2)) {
                // Last used number was in Range 2
                if(isNumberInRange(lastUsedValue + 1, range2)) {
                    nextNumber = lastUsedValue + 1;
                    checkPercentConsumed(nextNumber, range1.getReplenishAt(), rapidReservation.getInttraCompanyId());
                }
            }
            else {
            	// last used is in neither known range, fall back to range1 if present or range 2
                if (range1 != null) {
                    nextNumber = range1.getStartingValue();
                    checkPercentConsumed(nextNumber, range1.getReplenishAt(), rapidReservation.getInttraCompanyId());
                }
                else if (range2 != null) {
                    nextNumber = range2.getStartingValue();
                    checkPercentConsumed(nextNumber, range2.getReplenishAt(), rapidReservation.getInttraCompanyId());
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

    private void checkPercentConsumed(Long nextNumber, Long replenishAt, String inttraCompanyId) {
        if (nextNumber != null && replenishAt != null) {
            float percent = Float.valueOf(nextNumber) / Float.valueOf(replenishAt);
            if (percent > 0.8) {
                log.info(String.format("More than 80 percent of Rapid reservation numbers consumed for: %s with last value used as %s", inttraCompanyId, nextNumber.toString()));
            }
        }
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
            if(networkParticipant != null && networkParticipant.getAddress() != null) {
                String geoLocationId = networkParticipant.getAddress().stream()
                    .map(Address::getGeoLocationId).filter(Objects::nonNull).findFirst().orElse(null);
                if(!Strings.isNullOrEmpty(geoLocationId) && StringUtils.isNumeric(geoLocationId)) {
                    return geographyService.getGeographyById(Integer.valueOf(geoLocationId)).orElse(null);
                }
            }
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

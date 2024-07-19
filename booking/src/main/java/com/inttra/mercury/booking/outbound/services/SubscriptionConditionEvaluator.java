package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.BookingSource;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.condition.ConditionEvaluator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class SubscriptionConditionEvaluator {

    private static final String INTTRA = "INTTRA";
    private static final String USER = "User";
    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;
    private UserService userService;

    @Inject
    public SubscriptionConditionEvaluator(GeographyService geographyService,
                                          NetworkParticipantService networkParticipantService,
                                          UserService userService) {
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.userService = userService;
    }

    public List<Subscription> evaluateSubscriptionConditions(List<Subscription> subscriptionList , Booking booking, Function<List<Action>, Boolean> actionPredicate) {
        if (subscriptionList == null || subscriptionList.isEmpty()) {
            return subscriptionList;
        }
        Map<String, Object> conditionValueMap = getValuesForConditionEvaluation(booking);
        return evaluateSubscriptionConditions(subscriptionList, conditionValueMap, actionPredicate);
    }

    public List<Subscription> evaluateSubscriptionConditions(List<Subscription> subscriptionList , Map<String, Object> conditionValueMap, Function<List<Action>, Boolean> actionPredicate) {
        List<Subscription> resultSubscriptionList = new ArrayList<>();
        if (subscriptionList == null || subscriptionList.isEmpty()) {
            return subscriptionList;
        }
        subscriptionList.forEach(subscription -> {
            if(evaluateSubscriptionCondition(subscription, conditionValueMap, actionPredicate)) {
                resultSubscriptionList.add(subscription);
            }
        });

        return resultSubscriptionList;
    }

    public boolean evaluateSubscriptionCondition(Subscription subscription , Map<String, Object> conditionValueMap, Function<List<Action>, Boolean> actionPredicate) {
        if (subscription != null && subscription.getActions() != null && actionPredicate.apply(subscription.getActions())) {
            return ConditionEvaluator.evaluateConditions(Collections.unmodifiableList(subscription.getConditions()), subscription.getConditionOperator(), conditionValueMap, false);
        }

        return false;
    }

    public Map<String, Object> getValuesForConditionEvaluation(Booking booking) {
        return getValuesForConditionEvaluation(booking, null);
    }

    public Map<String, Object> getValuesForConditionEvaluation(Booking booking, BookingDetail detail) {
        Map<String, Object> valuesMap = new HashMap<>();
        Geography placeOfReceipt = getPlaceOfReceipt(booking);
        Geography portOfLoad = getPortOfLoad(booking);
        Geography bookingOffice = getBookingOffice(booking);
        Geography bookersLocation = getBookersLocation(booking);
        Country bookersCountry = getBookersCountry(booking);
        BookingState bookingState = detail == null? booking.calcState() : detail.getState();

        String contextCode = "";
        if (bookingState != null) {
            if (detail != null && detail.isSOBooking()) {
                contextCode = "requestSO";
            } else {
                contextCode = bookingState.getContextCode();
            }
        }

        valuesMap.put(getConditionKey(TargetType.CONTEXT_CODE, ValueType.CONTEXT_CODE), contextCode);
        
        // PlaceOfReceipt UNLOC
        valuesMap.put(getConditionKey(TargetType.PLACE_OF_RECEIPT, ValueType.UNLOC), getUnlocCode(placeOfReceipt));

        // PlaceOfReceipt Country Code
        valuesMap.put(getConditionKey(TargetType.PLACE_OF_RECEIPT, ValueType.COUNTRY_CODE), getCountryCode(placeOfReceipt));

        // PortOfLoad UNLOC
        valuesMap.put(getConditionKey(TargetType.PORT_OF_LOAD, ValueType.UNLOC), getUnlocCode(portOfLoad));

        // PortOfLoad Country Code
        valuesMap.put(getConditionKey(TargetType.PORT_OF_LOAD, ValueType.COUNTRY_CODE), getCountryCode(portOfLoad));

        // BookingOffice UNLOC
        valuesMap.put(getConditionKey(TargetType.BOOKING_OFFICE, ValueType.UNLOC), getUnlocCode(bookingOffice));

        // BookingOffice Country Code
        valuesMap.put(getConditionKey(TargetType.BOOKING_OFFICE, ValueType.COUNTRY_CODE), getCountryCode(bookingOffice));

        // BookersLocation UNLOC
        valuesMap.put(getConditionKey(TargetType.BOOKERS_LOCATION, ValueType.UNLOC), getUnlocCode(bookersLocation));

        // BookersLocation Country Code
        valuesMap.put(getConditionKey(TargetType.BOOKERS_LOCATION, ValueType.COUNTRY_CODE), (!Strings.isNullOrEmpty(getCountryCode(bookersLocation))) ? getCountryCode(bookersLocation) : (bookersCountry != null ? getCountryCodeFromCountry(bookersCountry) : ""));

        // Booking State
        valuesMap.put(getConditionKey(TargetType.BOOKING_STATE, ValueType.BOOKING_STATE), bookingState != null ? bookingState.toString() : "");

        // DGS Booking
        valuesMap.put(getConditionKey(TargetType.IS_DGS_BOOKING, ValueType.BOOLEAN), String.valueOf(booking.hasDangerousGoods()));

        // Booking Source.
        valuesMap.put(getConditionKey(TargetType.BOOKING_SOURCE, ValueType.BOOKING_SOURCE), booking.isNonInttraBooking() ? BookingSource.NON_INTTRA.toString() : BookingSource.INTTRA.toString());

        //BookerId
        valuesMap.put(getConditionKey(TargetType.BOOKER, ValueType.INTTRA_COMPANY_ID), booking.getBookerId());

        // TransactionParty
        valuesMap.put(getConditionKey(TargetType.TRANSACTION_PARTY, ValueType.INTTRA_COMPANY_ID), getAllTransactionPartyId(booking));

        // Booking Channel - only applicable for Inttra bookings, valid channel values and context code being present
        if (!booking.isNonInttraBooking() &&
                isBookingChannelConditionApplicable(booking) &&
                bookingState != null && BookingProcessorTask.CPD.equalsIgnoreCase(bookingState.getContextCode())) {
            valuesMap.put(getConditionKey(TargetType.BOOKING_ORIGINATED_CHANNEL, ValueType.CHANNEL), getBookingChannel(booking));
        }

        //idp Provider of booker
        valuesMap.put(getConditionKey(TargetType.IDP_PROVIDER, ValueType.IDP_PROVIDER), getIdpProvider(booking));
        return valuesMap;
    }

    private String getConditionKey(TargetType targetType, ValueType valueType) {
        Objects.requireNonNull(targetType);
        Objects.requireNonNull(valueType);
        return String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, targetType.name(), valueType.name());
    }

    private List<String> getAllTransactionPartyId(Booking booking) {
        List<TransactionParty> allHeaderParties;
        if (booking.isCoreBooking()) {
            allHeaderParties = booking.calcAllHeaderParties();
        } else {
            allHeaderParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
        }

        if (allHeaderParties != null && !allHeaderParties.isEmpty()) {
            return allHeaderParties.stream().filter(Objects::nonNull)
                    .filter(t -> !Strings.isNullOrEmpty(t.getPartyINTTRACompanyId()))
                    .map(TransactionParty::getPartyINTTRACompanyId).distinct().collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private String getUnlocCode(Geography geography) {
        return geography != null ? Strings.nullToEmpty(geography.getUnLocode()) : "";
    }

    private String getCountryCode(Geography geography) {
        return geography != null ? getCountryCodeFromGeography(geography) : "";
    }

    private Geography getPlaceOfReceipt(Booking booking) {
        try {
            return getTransactionLocation(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND), LocationType.PlaceOfReceipt);
        }
        catch (Exception ex) {
            // do not break the flow if there is issues with fetching the values
            log.error("Exception while fetching PlaceOfReceipt: ", ex);
            return null;
        }
    }

    private Geography getBookingOffice(Booking booking) {
        try {
                return getTransactionLocation(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND), LocationType.BookingOffice);
            }
        catch (Exception ex) {
            log.error("Exception while fetching BookingOffice: ", ex);
            // do not break the flow if there is issues with fetching the values
            return null;
        }
    }

    private Geography getPortOfLoad(Booking booking) {
        try {
            BookingState bookingState =  booking.calcState();
            switch (bookingState) {
                case REQUEST:
                case AMEND:
                case PENDING:
                case CONFIRM:
                    return getLocationFromTransportLegs(booking, Arrays.asList(bookingState));

                case CANCEL:
                case REPLACE:
                case DECLINE:
                    return getLocationFromTransportLegs(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND));

                default:
                    return null;
            }
        }
        catch (Exception ex) {
            log.error("Exception while fetching PortOfLoad: ", ex);
            // do not break the flow if there is issues with fetching the values
            return null;
        }
    }

    private Geography getBookersLocation(Booking booking) {
        try {
            if(!Strings.isNullOrEmpty(booking.getBookerId())) {
                NetworkParticipant networkParticipant = networkParticipantService.getByInttraCompanyId(booking.getBookerId()).orElse(null);
                return getGeographyFromNetworkParticipant(networkParticipant);
            }
            return null;
        }
        catch (Exception ex) {
            log.error("Exception while fetching BookersLocation: ", ex);
            // do not break the flow if there is issues with fetching the values
            return null;
        }
    }
    
    public Geography getGeographyFromNetworkParticipant(NetworkParticipant networkParticipant) {
        if(networkParticipant != null && networkParticipant.getAddress() != null) {
            String geoLocationId = networkParticipant.getAddress().stream()
                    .map(Address::getGeoLocationId).filter(Objects::nonNull).findFirst().orElse(null);
            if(!Strings.isNullOrEmpty(geoLocationId) && StringUtils.isNumeric(geoLocationId)) {
                return geographyService.getGeographyById(Integer.valueOf(geoLocationId)).orElse(null);
            }
        }
        return null;
    }
    
    public Country getCountryFromNetworkParticipant(NetworkParticipant networkParticipant) {
        if (networkParticipant != null && networkParticipant.getAddress() != null) {
            String countryName = networkParticipant.getAddress().stream()
                    .map(Address::getCountry).filter(Objects::nonNull).findFirst().orElse(null);
            if (!Strings.isNullOrEmpty(countryName)) {                
                return geographyService.getCountryByName(countryName).orElse(null);
            }
        }
        return null;
    }

    private Country getBookersCountry(Booking booking) {
        try {
            if(!Strings.isNullOrEmpty(booking.getBookerId())) {
                NetworkParticipant networkParticipant = networkParticipantService.getByInttraCompanyId(booking.getBookerId()).orElse(null);
                return getCountryFromNetworkParticipant(networkParticipant);
            }
            return null;
        }
        catch (Exception ex) {
            log.error("Exception while fetching BookersLocation: ", ex);
            // do not break the flow if there is issues with fetching the values
            return null;
        }
    }

    private Geography getLocationFromTransportLegs(Booking booking, List<BookingState> bookingStateList) {
        List<BookingDetail> filteredBookingDetails = booking.getDetails().stream()
            .filter(x -> bookingStateList.contains(x.getState())).collect(Collectors.toList());
        if(filteredBookingDetails != null && !filteredBookingDetails.isEmpty()) {
            Contract contract = filteredBookingDetails.get(filteredBookingDetails.size() -1).getPayload();
            EnrichedAttributes enrichedAttributes = filteredBookingDetails.get(filteredBookingDetails.size() -1).getEnrichedAttributes();
            if(contract != null && enrichedAttributes != null) {
                Location mainCarriageStartLocation =  contract.calcTrasnportLegs().stream()
                    .filter(x -> TransportStageType.MainCarriage.equals(x.getStage()))
                    .map(TransportLeg::getStartLocation).filter(Objects::nonNull).findFirst().orElse(null);
                return enrichedAttributes.getLocationAdditionalInfoForLocation(mainCarriageStartLocation)
                    .map(LocationAdditionalInfo::getGeography).orElse(null);
            }
        }

        return null;
    }

    private Geography getTransactionLocation(Booking booking, List<BookingState> bookingStateList, LocationType locationType) {
        List<BookingDetail> filteredBookingDetails = booking.getDetails().stream()
            .filter(x -> bookingStateList.contains(x.getState())).collect(Collectors.toList());
        if(filteredBookingDetails != null && !filteredBookingDetails.isEmpty()) {
            EnrichedAttributes enrichedAttributes = filteredBookingDetails.get(filteredBookingDetails.size() -1).getEnrichedAttributes();
            if(enrichedAttributes != null && enrichedAttributes.getTransactionLocationInfoList() != null) {
                return enrichedAttributes.getTransactionLocationInfoList().stream().filter(locationAdditionalInfo ->
                locationType.equals(locationAdditionalInfo.getLocationType())).filter(Objects::nonNull).map(LocationAdditionalInfo::getGeography).filter(Objects::nonNull)
                    .findFirst().orElse(null);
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
        return null;
    }

    public String getCountryCodeFromCountry(Country country) {
        if (country != null && country.getIdentifiers() != null) {
            return country.getIdentifiers().stream().filter(x -> CountryIdentifierType.ISOAlpha2.equals(x.getType()))
                    .map(CountryIdentifier::getValue).findFirst().orElse("");
        }
        return null;
    }

    private boolean isBookingChannelConditionApplicable(Booking booking) {
        BookingDetail bookingDetail = booking.getEarliestCustomerBookingDetail();
        if (bookingDetail == null) {
            return false;
        }
        Channel channel = booking.getEarliestCustomerBookingDetail().getChannel();
        if (channel == null) {
            return false;
        }
        return true;
    }

    private String getBookingChannel(Booking booking) {
        return booking.getEarliestCustomerBookingDetail().getChannel().name();
    }

    private String getIdpProvider(Booking booking) {
        BookingDetail latestCustomerVersion = booking.getLatestCustomerBookingDetail();

        if (latestCustomerVersion != null) {
            Audit audit = latestCustomerVersion.getAudit();
            if ( audit != null && StringUtils.isNotBlank(audit.getCreatedById()) && USER.equalsIgnoreCase(audit.getCreatedByType())) {
                User user = this.userService.getUserById(audit.getCreatedById());
                if (user != null) {
                    return StringUtils.isBlank(user.getIdpProvider()) ? INTTRA : user.getIdpProvider();
                }
            }
        }

        return "";
    }
}

package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.networkservices.subscription.ConditionEvaluator;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class SubscriptionConditionEvaluator {

    private GeographyService geographyService;
    private NetworkParticipantServiceImpl networkParticipantService;

    @Inject
    public SubscriptionConditionEvaluator(GeographyService geographyService, NetworkParticipantServiceImpl networkParticipantService) {
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
    }

    public List<Subscription> evaluateSubscriptionConditions(List<Subscription> subscriptionList , Booking booking, Function<List<Action>, Boolean> actionPredicate) {
        List<Subscription> resultSubscriptionList = new ArrayList<>();
        
        if (subscriptionList == null) {
            return subscriptionList;
        }

        Map<String, String> conditionValueMap = getValuesForConditionEvaluation(booking);
        for (Subscription subscription : subscriptionList ) {
            if (subscription.getActions() != null && actionPredicate.apply(subscription.getActions())) {
                if (subscription.getConditions() != null && !subscription.getConditions().isEmpty()) {
                    boolean subscriptionStatus = subscription.getConditions().stream().map(condition -> condition.evaluateCondition(conditionValueMap))
                            .reduce((statusX, statusY) -> statusX && statusY).orElse(false);
                    if (subscriptionStatus) {
                        resultSubscriptionList.add(subscription);
                    }
                } else {
                    resultSubscriptionList.add(subscription);
                }
            }
        }
        return resultSubscriptionList;
    }

    private Map<String, String> getValuesForConditionEvaluation(Booking booking) {
        Map<String, String> valuesMap = new HashMap<>();
        Location placeOfReceipt = getPlaceOfReceipt(booking);
        Location portOfLoad = getPortOfLoad(booking);
        Location bookingOffice = getBookingOffice(booking);
        Location bookersLocation = getBookersLocation(booking);

        valuesMap.put(ConditionEvaluator.CONDITION_CONTEXT_CODE, booking.calcState().getContextCode());
        
        // PlaceOfReceipt UNLOC
        valuesMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC, getUnlocCode(placeOfReceipt));

        // PlaceOfReceipt Country Code
        valuesMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE, getCountryCode(placeOfReceipt));

        // PortOfLoad UNLOC
        valuesMap.put(ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC, getUnlocCode(portOfLoad));

        // PortOfLoad Country Code
        valuesMap.put(ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE, getCountryCode(portOfLoad));

        // BookingOffice UNLOC
        valuesMap.put(ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC, getUnlocCode(bookingOffice));

        // BookingOffice Country Code
        valuesMap.put(ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE, getCountryCode(bookingOffice));

        // BookersLocation UNLOC
        valuesMap.put(ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC, getUnlocCode(bookersLocation));

        // BookersLocation Country Code
        valuesMap.put(ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE, getCountryCode(bookersLocation));

        return valuesMap;

    }



    private String getUnlocCode(Location location) {
        if(location != null) {
            return location.getIdentifierValue();
        }
        return "";
    }

    private String getCountryCode(Location location) {
        if(location != null && LocationIdentifierType.UNLOC.equals(location.getIdentifierType())
            && !Strings.isNullOrEmpty(location.getIdentifierValue())) {
          Optional<Country> country =  geographyService.getByLocationCode(location.getIdentifierValue())
              .flatMap(geo -> geographyService.getCountryById(geo.getCountryId()));
          if(country.isPresent()) {
              return  getCountryCodeValue(country.get());
          }
        }
        return "";
    }

    private Location getPlaceOfReceipt(Booking booking) {
        BookingState bookingState =  booking.calcState();
        switch (bookingState) {
            case REQUEST:
            case AMEND:
                return getTransactionLocation(booking, Arrays.asList(bookingState), LocationType.PlaceOfReceipt);

            case CANCEL:
            case PENDING:
            case CONFIRM:
            case DECLINE:
                return getTransactionLocation(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND), LocationType.PlaceOfReceipt);

            default:
                return null;
        }
    }

    private Location getPortOfLoad(Booking booking) {
        BookingState bookingState =  booking.calcState();
        switch (bookingState) {
            case REQUEST:
            case AMEND:
            case PENDING:
            case CONFIRM:
                return getLocationFromTransportLegs(booking, Arrays.asList(bookingState));

            case CANCEL:
            case DECLINE:
                return getLocationFromTransportLegs(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND));

            default:
                return null;
        }
    }

    private Location getBookingOffice(Booking booking) {
        BookingState bookingState =  booking.calcState();
        switch (bookingState) {
            case REQUEST:
            case AMEND:
                return getTransactionLocation(booking, Arrays.asList(bookingState), LocationType.BookingOffice);

            case CANCEL:
            case PENDING:
            case CONFIRM:
            case DECLINE:
                return getTransactionLocation(booking, Arrays.asList(BookingState.REQUEST, BookingState.AMEND), LocationType.BookingOffice);

            default:
                return null;
        }
    }

    private Location getBookersLocation(Booking booking) {
        NetworkParticipant networkParticipant = networkParticipantService.getByInttraCompanyId(booking.getBookerId()).orElse(null);
        if(networkParticipant != null && networkParticipant.getAddress() != null) {
             String geoLocationId = networkParticipant.getAddress().stream()
                 .map(Address::getGeoLocationId).filter(Objects::nonNull).findFirst().orElse(null);
             if(!Strings.isNullOrEmpty(geoLocationId) && StringUtils.isNumeric(geoLocationId)) {
                 Optional<Geography> geography = geographyService.getGeographyById(Integer.valueOf(geoLocationId));
                 if(geography.isPresent()){
                     Optional<Country> country = geographyService.getCountryById(geography.get().getCountryId());
                     String unlocCode = geography.map(Geography::getUnLocode).orElse(null);
                     String countryCodeValue = getCountryCodeValue(country.get());
                     return Location.builder().identifierType(LocationIdentifierType.UNLOC)
                         .identifierValue(unlocCode)
                         .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                             .countryCodeType(CountryCodeType.ISO.toString())
                             .countryCodeValue(countryCodeValue)
                             .build()).build();
                 }
             }
        }
        return null;
    }

    private String getCountryCodeValue(Country country) {
        if(country != null){
            return country.getIdentifiers().stream().filter(x -> x.getType() == CountryIdentifierType.ISOAlpha2)
                .findFirst().map(x -> x.getValue()).orElse(null);
        }
        return null;
    }

    private Location getLocationFromTransportLegs(Booking booking, List<BookingState> bookingStateList) {
        List<BookingDetail> filteredBookingDetails = booking.getDetails().stream()
            .filter(x -> bookingStateList.contains(x.getState())).collect(Collectors.toList());
        if(filteredBookingDetails != null && !filteredBookingDetails.isEmpty()){
            Contract contract = filteredBookingDetails.get(filteredBookingDetails.size() -1).getPayload();
            EnrichedAttributes enrichedAttributes = filteredBookingDetails.get(filteredBookingDetails.size() -1).getEnrichedAttributes();

            Optional<TransportLeg> mainCarriageTransLeg = contract.calcTrasnportLegs().stream()
                .filter(x -> TransportStageType.MainCarriage.equals(x.getStage())).findFirst();

            return resolveLocation(mainCarriageTransLeg.map(TransportLeg::getStartLocation).orElse(null), enrichedAttributes);
        }

        return null;
    }

    private Location getTransactionLocation(Booking booking, List<BookingState> bookingStateList, LocationType locationType) {
        List<BookingDetail> filteredBookingDetails = booking.getDetails().stream()
            .filter(x -> bookingStateList.contains(x.getState())).collect(Collectors.toList());
        if(filteredBookingDetails != null && !filteredBookingDetails.isEmpty()) {
            Contract latestContract = filteredBookingDetails.get(filteredBookingDetails.size() -1).getPayload();
            EnrichedAttributes enrichedAttributes = filteredBookingDetails.get(filteredBookingDetails.size() -1).getEnrichedAttributes();
            if(latestContract != null) {
                Location location = latestContract.getTransactionLocations().stream()
                    .filter(x -> locationType.equals(x.getLocationType())).findFirst().orElse(null);
                return resolveLocation(location,enrichedAttributes);
            }
        }

        return null;
    }

    private Location resolveLocation(Location sourceLocation, EnrichedAttributes enrichedAttributes) {
        if(sourceLocation != null) {
            if(LocationIdentifierType.UNLOC.equals(sourceLocation.getIdentifierType())) {
                return  sourceLocation;
            }
            else if(LocationIdentifierType.PartnerAlias.equals(sourceLocation.getLocationType()) &&
                enrichedAttributes != null && enrichedAttributes.getTransactionLocationInfoList() != null) {
                Optional<LocationAdditionalInfo> locationAdditionalInfo =  enrichedAttributes.getTransactionLocationInfoList().stream()
                    .filter(x -> x.getLocationType().equals(sourceLocation.getLocationType())
                        && x.getIdentifierValue().equals(sourceLocation.getIdentifierValue()))
                    .findFirst();
                if(locationAdditionalInfo.isPresent()) {
                    String unlocCode = locationAdditionalInfo.map(LocationAdditionalInfo::getGeography).map(Geography::getUnLocode).orElse("");
                    return Location.builder().identifierType(LocationIdentifierType.UNLOC).identifierValue(unlocCode).build();
                }
            }
        }
        return null;
    }
}

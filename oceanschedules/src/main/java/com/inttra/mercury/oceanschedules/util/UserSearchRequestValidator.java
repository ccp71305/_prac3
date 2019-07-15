package com.inttra.mercury.oceanschedules.util;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.math.NumberUtils;

import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_GEOGRAPHY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_GEOGRAPHY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_SCAC_CODE_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.INCLUDE_NEARBY_DESTINATION_PORTS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.INCLUDE_NEARBY_ORIGIN_PORTS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.OPTIONAL_SCHEDULE_SEARCH_REQUEST_PARAMETERS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.REQUIRED_SCHEDULE_SEARCH_REQUEST_PARAMETERS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;

@Slf4j
@Singleton
public class UserSearchRequestValidator {

    private static final String TRUE_STR = Boolean.TRUE.toString();
    private static final String FALSE_STR = Boolean.FALSE.toString();
    private static final DateTimeFormatter SCHEDULE_QUERY_DATE_RANGE_PATTERN = DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());

    private final GeographyClient geographyClient;
    private final OceanSchedulesConfig config;
    private final CarrierService carrierService;
    private final Map<String, Set<String>> portGroups = new HashMap<>();

    @Inject
    public UserSearchRequestValidator(CarrierService carrierService,
                                      GeographyClient geographyClient,
                                      OceanSchedulesConfig config) {
        this.geographyClient = geographyClient;
        this.config = config;
        this.carrierService = carrierService;
        pivotPortGroups();
    }

    /**
     * Create map with key as PortName and set of location codes as values
     */
    private void pivotPortGroups() {
        for( Map.Entry<String,String> entry : config.getSurroundingPortMapping().entrySet()) {
            Set<String> unLocs = portGroups.getOrDefault(entry.getValue(), new HashSet<>());
            unLocs.add(entry.getKey());
            portGroups.put(entry.getValue(), unLocs);
        }
    }

    /**
     * Validate requested parameter provided by user
     * @param userRequestParams - User request parameters, submitted to OS Search API
     * @return Verified query parameters
     */
    public Map<String, Object> validate(MultivaluedMap<String, String> userRequestParams) {
        Map<String, Object> queryParams = new HashMap<>();
        addRequiredInputParams(userRequestParams, queryParams);
        addOptionalInputParams(userRequestParams, queryParams);

        validateSearchDateType(queryParams);
        validateSearchDateValue(queryParams);
        validateWeeksOut(queryParams);
        validateBooleanValue(queryParams, INCLUDE_NEARBY_ORIGIN_PORTS, MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT);
        validateBooleanValue(queryParams, INCLUDE_NEARBY_DESTINATION_PORTS, MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_DESTINATION_PORTS_PARAM_FORMAT);
        validateBooleanValue(queryParams, DIRECT_ONLY, MercuryOSRequestException.MER_OSREQ_EX.INVALID_DIRECT_ONLY_FORMAT);
        validateCarrier(queryParams);
        validatePorts(queryParams);
        return queryParams;
    }

    /**
     * Verify required parameters were provided
     * @param userRequestParams User provided parameters, submitted to OS Search API
     * @param queryParams Map of required keys and their values (as provided by the user)
     */
    private void addRequiredInputParams(MultivaluedMap<String, String> userRequestParams, Map<String, Object> queryParams) {
        Set<String> keys = userRequestParams.keySet();
        REQUIRED_SCHEDULE_SEARCH_REQUEST_PARAMETERS.forEach(requiredKey -> {
            String value = userRequestParams.getFirst(requiredKey);
            if (!keys.contains(requiredKey) || Strings.isNullOrEmpty(value)) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
            queryParams.put(requiredKey, value);
        });
    }

    /**
     * Verify optional parameters are valid. Invalid keys values are ignored
     * @param userRequestParams User provided parameters, submitted to OS Search API
     * @param queryParams Updated map of valid optional keys
     */
    private void addOptionalInputParams(MultivaluedMap<String, String> userRequestParams, Map<String, Object> queryParams) {
        OPTIONAL_SCHEDULE_SEARCH_REQUEST_PARAMETERS.forEach(optionalKey -> {
            String value = userRequestParams.getFirst(optionalKey);
            if (!Strings.isNullOrEmpty(value)) {
                queryParams.put(optionalKey, value);
            }
        });
    }

    /**
     * Verify weeksOut is an integer and with 1 to 6 weeks
     * @param queryParams Map containing verified user request parameters
     */
    private void validateWeeksOut(Map<String, Object> queryParams) {
        String weeksOut = (String) queryParams.get(WEEKS_OUT);
        int weeksAsInt = NumberUtils.toInt(weeksOut);
        if (weeksAsInt < 1 || weeksAsInt > 6) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_WEEKS_OUT);
        }
        queryParams.put(WEEKS_OUT, weeksAsInt);
    }

    /**
     * Verify searchByDateType is valid
     * @param queryParams Map containing verified user request parameters
     */
    private void validateSearchDateType(Map<String, Object> queryParams) {
        String searchDateTypeValue = (String) queryParams.get(SEARCH_DATE_TYPE);
        for (SearchDateType searchDateType : SearchDateType.values()) {
            if (searchDateType.name().equals(searchDateTypeValue)) {
                return;
            }
        }
        throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
    }

    /**
     * Verify searchByDate value is valid
     * @param queryParams Map containing verified user request parameters
     */
    private void validateSearchDateValue(Map<String, Object> queryParams) {
        String searchDateValue = (String) queryParams.get(SEARCH_DATE);
        try {
            LocalDate.parse(searchDateValue, SCHEDULE_QUERY_DATE_RANGE_PATTERN);
        } catch (Exception e) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);
        }
    }

    /**
     * Verify boolean value was provided, If not a valid boolen value, then throw error
     * @param queryParams Map containing verified user request parameters
     * @param key Key of value to be validated
     * @param errorType Error message in case of invalid boolean
     */
    private void validateBooleanValue(Map<String, Object> queryParams, String key, MercuryOSRequestException.MER_OSREQ_EX errorType) {
        String booleanValue = (String) queryParams.getOrDefault(key, "False");
        if ( TRUE_STR.equalsIgnoreCase(booleanValue) ||
                FALSE_STR.equalsIgnoreCase(booleanValue)) {
            queryParams.put(key, BooleanUtils.toBoolean(booleanValue));
        } else {
            throw new MercuryOSRequestException(errorType);
        }
    }

    /**
     * Verify scac codes are valid.
     * - Ignore invalid scac codes
     * - Convert comma separated String into a a set of valid scac codes
     * - if no list is provided, use all scac codes
     * @param queryParams Map containing verified user request parameters
     */
    private void validateCarrier(Map<String, Object> queryParams) {
        Set<String> validScacCodes = carrierService.getScacCodes();
        String userRequestScacs = (String) queryParams.get(ScheduleSearchOptionalCriteria.SCACS.getAttribute());

        if (Strings.isNullOrEmpty(userRequestScacs)) {
            queryParams.put(ENRICH_SCAC_CODE_SET, validScacCodes);
        } else {
            Set<String> selectedScacs = Arrays.stream(userRequestScacs.toUpperCase().split(",")).map(String::trim).collect(Collectors.toSet());
            selectedScacs.removeIf(selectedScac -> {
                if (validScacCodes.contains(selectedScac.trim())) {
                    return false;
                } else {
                    log.warn("Ignoring invalid SCAC Code {}.", selectedScac);
                    return true;
                }
            });
            queryParams.put(ENRICH_SCAC_CODE_SET, selectedScacs);
        }
    }

    /**
     * Verify requested ports are valid (origin and destination)
     * Replace single location with set of location codes
     *      Including additional location codes from "alternate" locations and port groups, if needed
     * @param queryParams Map containing verified user request parameters
     */
    private void validatePorts(Map<String, Object> queryParams) {
        if (invalidateUnLocationCode(queryParams,
                ORIGIN_PORT,
                ENRICH_ORIGIN_GEOGRAPHY,
                ENRICH_ORIGIN_UNLOC_SET,
                INCLUDE_NEARBY_ORIGIN_PORTS)) {
            throw new MercuryOSRequestException(
                    MercuryOSRequestException.MER_OSREQ_EX.INVALID_ORIGIN);

        };

        if (invalidateUnLocationCode(queryParams,
                DESTINATION_PORT,
                ENRICH_DESTINATION_GEOGRAPHY,
                ENRICH_DESTINATION_UNLOC_SET,
                INCLUDE_NEARBY_DESTINATION_PORTS)) {
            throw new MercuryOSRequestException(
                    MercuryOSRequestException.MER_OSREQ_EX.INVALID_DESTINATION);
        };
    }

    /**
     * - Verify requested ports are valid (origin and destination)
     * - Add "alternate" location codes as searchable code
     *      Example: Searching for CNSHA includes alternate location CNSHG
     *               Searching for CNSHG includes alternate location CNSHA
     *               End result is that CNSHA and CNSHG will be used in searches when either is selected
     * - Add nearby ports if selected
     *      Nearby ports is a group of location codes.
     *      When one location of that group is selected, then all locations in that group are added
     *      TODO: Include "alternate" locations for each of the locations in the group?
     * @param queryParams Map containing verified user request parameters
     * @param requestedPortKey Query param key for location type of port (origin or destination)
     * @param enrichedGeographyKey Query param key for geography type of port (origin or destination)
     * @param enrichedUnlocSetKeyy Query param key for set of alternate location codes  (origin or destination)
     * @param nearbyPortKey Query param key for nearby by port flag (origin or destination)
     * @return TRUE - Port is invalid. FALSE - Port is valid
     */
    private boolean invalidateUnLocationCode(Map<String, Object> queryParams,
                                             String requestedPortKey,
                                             String enrichedGeographyKey,
                                             String enrichedUnlocSetKeyy,
                                             String nearbyPortKey) {
        String port = (String)queryParams.get(requestedPortKey);
        Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(port);
        if (!optGeography.isPresent()) {
            log.debug("Invalid uncode: {}", port);
            return true;
        }
        Geography geography = optGeography.get();
        queryParams.put(enrichedGeographyKey, geography);

        port = geography.getUnLocode();
        Set<String> unlocs = new HashSet<>();
        // 1. Add request un location code
        unlocs.add(port);

        // 2. Add previous un location codes
        unlocs.addAll(geography.getIdentifiersAndAssociations());

        // 3. Add nearby ports (if any and if requested)
        Boolean includeNearby = (Boolean)queryParams.get(nearbyPortKey);
        if (includeNearby) {
            unlocs.addAll(getNearbyPortsAsSet(port));
        }

        // Replace single port with set
        queryParams.put(enrichedUnlocSetKeyy, unlocs);
        return false;
    }

    /**
     * Search nearby ports for given location code.
     * Return all ports in group, if location is found.
     * Otherwise return empty set
     * @param port UN Location could to find within port groups
     * @return Set of un location codes within group, or empty set
     */
    private Set<String> getNearbyPortsAsSet(String port) {
        String portGroupName = config.getSurroundingPortMapping().get(port);
        if (portGroupName != null) {
            return portGroups.getOrDefault(portGroupName, new HashSet<>());
        }
        return Collections.emptySet();
    }
}

package com.inttra.mercury.oceanschedules.util;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;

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

@Slf4j
@Singleton
public class UserSearchRequestValidator {

    private static final String TRUE_STR = Boolean.TRUE.toString();
    private static final String FALSE_STR = Boolean.FALSE.toString();
    private static final String API = "API";
    private static final DateTimeFormatter SCHEDULE_QUERY_DATE_RANGE_PATTERN = DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());
    private final Set<String> apiScacCodes = new HashSet<>();
    private final Map<String, String> ediScacToCarrierIdmap = new HashMap<>();
    private final GeographyClient geographyClient;
    private final OceanSchedulesConfig config;
    private final Map<String, Set<String>> portGroups = new HashMap<>();

    @Inject
    public UserSearchRequestValidator(CarrierService carrierService,
                                      GeographyClient geographyClient,
                                      OceanSchedulesConfig config) {
        this.geographyClient = geographyClient;
        this.config = config;
        pivotPortGroups();
        for (CarrierData carrierData : carrierService.getCarriers()) {
            if (carrierData.getOsDataSourceType().contains("API")) {
                apiScacCodes.add(carrierData.getScacCode());
            } else {
                ediScacToCarrierIdmap.put(carrierData.getScacCode(), carrierData.getCarrierId());
            }
        }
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
        validateNearByPortFlag(queryParams, ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute());
        validateNearByPortFlag(queryParams, ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute());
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
        for (ScheduleSearchRequiredCriteria requiredParam : ScheduleSearchRequiredCriteria.values()) {
            String requiredKey = requiredParam.getAttribute();
            String value = userRequestParams.getFirst(requiredKey);
            if (!keys.contains(requiredKey) || Strings.isNullOrEmpty(value)) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
            queryParams.put(requiredKey, value);
        }
    }

    /**
     * Verify optional parameters are valid. Invalid keys values are ignored
     * @param userRequestParams User provided parameters, submitted to OS Search API
     * @param queryParams Updated map of valid optional keys
     */
    private void addOptionalInputParams(MultivaluedMap<String, String> userRequestParams, Map<String, Object> queryParams) {
        for (ScheduleSearchOptionalCriteria optionalParam : ScheduleSearchOptionalCriteria.values()) {
            String optionalKey = optionalParam.getAttribute();
            String value = userRequestParams.getFirst(optionalKey);
            if (!Strings.isNullOrEmpty(value)) {
                queryParams.put(optionalKey, value);
            }
        }
    }

    /**
     * Verify searchByDateType is valid
     * @param queryParams Map containing verified user request parameters
     */
    private void validateSearchDateType(Map<String, Object> queryParams) {
        String searchDateTypeValue = (String) queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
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
        String searchDateValue = (String) queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
        try {
            LocalDate.parse(searchDateValue, SCHEDULE_QUERY_DATE_RANGE_PATTERN);
        } catch (Exception e) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);
        }
    }

    /**
     * Verify boolean value was provided for nearbyPorts flags
     * @param queryParams Map containing verified user request parameters
     */
    private void validateNearByPortFlag(Map<String, Object> queryParams, String nearbyPortKey) {
        String nearByPortValue = (String) queryParams.getOrDefault(nearbyPortKey, "False");
        if ( TRUE_STR.equalsIgnoreCase(nearByPortValue) ||
                FALSE_STR.equalsIgnoreCase(nearByPortValue)) {
            queryParams.put(nearbyPortKey, BooleanUtils.toBoolean(nearByPortValue));
        } else {
            throw new MercuryOSRequestException(
                    MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT);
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
        String userRequestScacs = (String) queryParams.get(ScheduleSearchOptionalCriteria.SCACS.getAttribute());
        Set<String> selectedScacs;
        if (Strings.isNullOrEmpty(userRequestScacs)) {
            queryParams.put(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute(), apiScacCodes);
            queryParams.put(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute(), new HashSet<>(ediScacToCarrierIdmap.values()));
        } else {
            selectedScacs = new HashSet<>(Arrays.asList(userRequestScacs.toUpperCase().split(",")));
            Set<String> api = new HashSet<>();
            Set<String> edi = new HashSet<>();
            for (String selectedScac : selectedScacs) {
                if (apiScacCodes.contains(selectedScac)) {
                    api.add(selectedScac);
                } else if (ediScacToCarrierIdmap.keySet().contains(selectedScac)) {
                    edi.add(ediScacToCarrierIdmap.get(selectedScac));
                } else {
                    log.debug("Invalid scac code {}", selectedScac);
                }
            }
            if (api.size() > 0) {
                queryParams.put(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute(), api);
            }
            if (edi.size() > 0) {
                queryParams.put(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute(), edi);
            }
        }
    }

    /**
     * Verify requested ports are valid (origin and destination)
     * Replace single location with set of location codes
     *      Including additional location codes from "alternate" locations and port groups, if needed
     * @param queryParams Map containing verified user request parameters
     */
    private void validatePorts(Map<String, Object> queryParams) {
        if (!validateUnLocationCode(queryParams,
                ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(),
                ScheduleSearchEnrichmentFields.ORIGIN_GEOGRAPHY.getAttribute(),
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute())) {
            throw new MercuryOSRequestException(
                    MercuryOSRequestException.MER_OSREQ_EX.INVALID_ORIGN);

        };

        if (!validateUnLocationCode(queryParams,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(),
                ScheduleSearchEnrichmentFields.DESTINATION_GEOGRAPHY.getAttribute(),
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute())) {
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
     * @param portKey Query param key for location type of port (origin or destination)
     * @param geographyKey Query param key for geography type of port (origin or destination)
     * @param nearbyPortKey Query param key for nearby by port flag (origin or destination)
     */
    private boolean validateUnLocationCode(Map<String, Object> queryParams,
                                        String portKey,
                                        String geographyKey,
                                        String nearbyPortKey) {
        String port = (String)queryParams.get(portKey);
        Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(port);
        if (!optGeography.isPresent()) {
            log.debug("Invalid uncode: {}", port);
            return false;
        }
        Geography geography = optGeography.get();
        queryParams.put(geographyKey, geography);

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
        queryParams.put(portKey, unlocs);
        return true;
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

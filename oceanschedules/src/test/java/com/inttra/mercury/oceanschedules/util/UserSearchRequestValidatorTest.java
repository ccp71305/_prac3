package com.inttra.mercury.oceanschedules.util;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(JMockit.class)
public class UserSearchRequestValidatorTest {
    @Mocked
    CarrierService carrierService;

    @Mocked
    GeographyClient geographyClient;

    OceanSchedulesConfig config;

    private String PG1 = "US_EAST";
    private String USNYC = "USNYC";
    private String USEWR = "USEWR";

    private String PG2 = "CHINA";
    private String CNSHA = "CNSHA";
    private String CNSGH = "CNSGH";
    GeographyIdentifier<LocationIdentifierType> cnsghId = new GeographyIdentifier();
    GeographyIdentifier<LocationIdentifierType> cnshaId = new GeographyIdentifier();

    private String AUMEL = "AUMEL";

    private Geography USEWR_GEO = new Geography();
    private Geography USNYC_GEO = new Geography();
    private Geography CNSHA_GEO = new Geography();
    private Geography CNSGH_GEO = new Geography();
    private Geography AUMEL_GEO = new Geography();

    private List<CarrierData> carrierDataList = new ArrayList<>();
    private String CMDU = "CMDU";
    private String CMDU_ID = "2";
    private String SUDU = "SUDU";
    private String SUDU_ID = "1";


    private Map<String, String> portGroups = new HashMap<>();
    private UserSearchRequestValidator userSearchRequestValidator;

    @Before
    public void setUp() throws Exception {
        cnsghId.setValue(CNSHA);
        cnshaId.setValue(CNSGH);
        USEWR_GEO.setUnLocode(USEWR);
        USNYC_GEO.setUnLocode(USNYC);
        CNSHA_GEO.setUnLocode(CNSHA);
        CNSHA_GEO.setIdentifiers(Arrays.asList(cnshaId));
        CNSGH_GEO.setUnLocode(CNSGH);
        CNSGH_GEO.setIdentifiers(Arrays.asList(cnsghId));
        AUMEL_GEO.setUnLocode(AUMEL);

        CarrierData carrierData = new CarrierData();
        carrierData.setScacCode(SUDU);
        carrierData.setCarrierId(SUDU_ID);
        carrierData.setOsDataSourceType(Arrays.asList("EDI"));
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setScacCode(CMDU);
        carrierData.setCarrierId(CMDU_ID);
        carrierData.setOsDataSourceType(Arrays.asList("API"));
        carrierDataList.add(carrierData);

        portGroups.put(USNYC, PG1);
        portGroups.put(USEWR, PG1);
        portGroups.put(CNSHA, PG2);
        portGroups.put(CNSGH, PG2);
        config = new OceanSchedulesConfig();
        config.setSurroundingPortMapping(portGroups);
        userSearchRequestValidator = new UserSearchRequestValidator(carrierService, geographyClient, config);
    }

    @Test
    public void noInputParam() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        MultivaluedMap<String, String> userRequestParams = new MultivaluedHashMap<>();
        try {
            userSearchRequestValidator.validate(userRequestParams);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingOriginPort() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute());
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingDestinationPort() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute());
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingSearchDate() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingSearchDateType() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingWeeksOut() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute());
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void skipInvalidParameter() {
        new Expectations() {{
            carrierService.getCarriers(); result = carrierDataList;
            geographyClient.getGeoLocationDataByCode(AUMEL); result = Optional.of(AUMEL_GEO);
            geographyClient.getGeoLocationDataByCode(USNYC); result = Optional.of(USNYC_GEO);
        }};

        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.add(INVALID, INVALID);
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);
        assertFalse(result.containsKey(INVALID));
    }

    @Test
    public void invalidSearchDateType() {
        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(), INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void invalidSearchDateValue() {
        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute(), INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void invalidNearbyPortFlag() {
        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst(ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute(), INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void skipInvalidScas() {
        new Expectations() {{
            config.getSurroundingPortMapping(); result = portGroups;
            carrierService.getCarriers(); result = carrierDataList;
            geographyClient.getGeoLocationDataByCode(AUMEL); result = Optional.of(AUMEL_GEO);
            geographyClient.getGeoLocationDataByCode(USNYC); result = Optional.of(USNYC_GEO);
        }};

        String INVALID = ",INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        String scacs = userRequestParams.getFirst(ScheduleSearchOptionalCriteria.SCACS.getAttribute());
        scacs = scacs + INVALID;
        userRequestParams.addFirst(ScheduleSearchOptionalCriteria.SCACS.getAttribute(), scacs);
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);

        assertEquals(((Set<String>)result.get(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute())).size(), 1);
        assertEquals((Set<String>)result.get(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute()), new HashSet<>(Arrays.asList(CMDU)));
        assertEquals(((Set<String>)result.get(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute())).size(), 1);
        assertEquals((Set<String>)result.get(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute()), new HashSet<>(Arrays.asList(SUDU_ID)));
    }

    /**
     * Defaults to all scacs, when no scacs are provided
     */
    @Test
    public void noScacs() {
        new Expectations() {{
            carrierService.getCarriers(); result = carrierDataList;
            geographyClient.getGeoLocationDataByCode(AUMEL); result = Optional.of(AUMEL_GEO);
            geographyClient.getGeoLocationDataByCode(USNYC); result = Optional.of(USNYC_GEO);
        }};

        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.remove(ScheduleSearchOptionalCriteria.SCACS.getAttribute());
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);

        assertEquals(((Set<String>)result.get(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute())).size(), 1);
        assertEquals((Set<String>)result.get(ScheduleSearchOptionalCriteria.API_SCACS.getAttribute()), new HashSet<>(Arrays.asList(CMDU)));
        assertEquals(((Set<String>)result.get(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute())).size(), 1);
        assertEquals((Set<String>)result.get(ScheduleSearchOptionalCriteria.EDI_CARRIER_ID.getAttribute()), new HashSet<>(Arrays.asList(SUDU_ID)));
    }

    /**
     * CNHSA as origin results in CNSHA and CNSGH un locations codes in set of Origin Ports
     * USNYC in port group results in USNYC and USEWR un locations codes in set of Destination Ports
     */
    @Test
    public void additionalLocCodes() {
        new Expectations() {{
            carrierService.getCarriers(); result = carrierDataList;
            geographyClient.getGeoLocationDataByCode(CNSHA); result = Optional.of(CNSHA_GEO);
            geographyClient.getGeoLocationDataByCode(USNYC); result = Optional.of(USNYC_GEO);
        }};

        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst( ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), CNSHA);
        userRequestParams.addFirst( ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute(), "true");
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);

        assertEquals(((Set<String>)result.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())).size(), 2);
        assertEquals((Set<String>)result.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()), new HashSet<>(Arrays.asList(CNSHA, CNSGH)));
        assertEquals(((Set<String>)result.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())).size(), 2);
        assertEquals((Set<String>)result.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()), new HashSet<>(Arrays.asList(USNYC, USEWR)));
    }

    @Test
    public void invalidPort() {
        new Expectations() {{
            carrierService.getCarriers(); result = carrierDataList;
            geographyClient.getGeoLocationDataByCode(CNSHA); result = Optional.empty();
        }};

        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_ORIGN.getErrorMessage();
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst( ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), CNSHA);
        try {
            UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
            validator.validate(userRequestParams);
            assertFalse("Exception not thrown", true);
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }

    }

    private MultivaluedMap<String, String>  createQueryParam() {
        MultivaluedMap<String, String> userRequestParams = new MultivaluedHashMap<>();
        userRequestParams.add( ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), AUMEL);
        userRequestParams.add( ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(), USNYC);
        userRequestParams.add( ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute(), "2019-01-01");
        userRequestParams.add( ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(), SearchDateType.ByDepartureDate.name());
        userRequestParams.add( ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute(), SearchDateType.ByDepartureDate.name());
        userRequestParams.add( ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute(), "false");
        userRequestParams.add( ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute(), "false");
        userRequestParams.add( ScheduleSearchOptionalCriteria.DIRECT_ONLY.getAttribute(), "false");
        userRequestParams.add( ScheduleSearchOptionalCriteria.SCACS.getAttribute(), SUDU + "," + CMDU);
        return userRequestParams;
    }
}
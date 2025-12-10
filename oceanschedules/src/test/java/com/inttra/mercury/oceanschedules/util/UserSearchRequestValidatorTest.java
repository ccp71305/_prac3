package com.inttra.mercury.oceanschedules.util;

import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserSearchRequestValidatorTest {

    @Mock
    CarrierService carrierService;

    @Mock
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
    private Set<String> carrierScacCodes = new HashSet<>();

    private Map<String, String> portGroups = new HashMap<>();
    private UserSearchRequestValidator userSearchRequestValidator;

    @BeforeEach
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
        carrierData.setScacCode(TestHelper.SUDU);
        carrierData.setCarrierId(TestHelper.SUDU_ID);
        carrierData.setOsDataSourceType(new HashSet<>(Arrays.asList(SharedConstants.EDI)));
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setScacCode(TestHelper.CMDU);
        carrierData.setCarrierId(TestHelper.CMDU_ID);
        carrierData.setOsDataSourceType(new HashSet<>(Arrays.asList(SharedConstants.API)));
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setScacCode(TestHelper.MAEU);
        carrierData.setCarrierId(TestHelper.MAEU_ID);
        carrierData.setOsDataSourceType(new HashSet<>(Arrays.asList(SharedConstants.API, SharedConstants.EDI)));
        carrierDataList.add(carrierData);

        carrierScacCodes.add(TestHelper.SUDU);
        carrierScacCodes.add(TestHelper.CMDU);
        carrierScacCodes.add(TestHelper.MAEU);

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
            userRequestParams.remove(SharedConstants.ORIGIN_PORT);
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingDestinationPort() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(SharedConstants.DESTINATION_PORT);
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingSearchDate() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(SharedConstants.SEARCH_DATE);
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingSearchDateType() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(SharedConstants.SEARCH_DATE_TYPE);
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void missingWeeksOut() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.remove(SharedConstants.WEEKS_OUT);
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void invalidNumberValueWeeksOut() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_WEEKS_OUT.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.addFirst(SharedConstants.WEEKS_OUT,"NUMBER");
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void belowMinNumberValueWeeksOut() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_WEEKS_OUT.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.addFirst(SharedConstants.WEEKS_OUT,"0");
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void aboveMaxNumberValueWeeksOut() {
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_WEEKS_OUT.getErrorMessage();
        try {
            MultivaluedMap<String, String> userRequestParams = createQueryParam();
            userRequestParams.addFirst(SharedConstants.WEEKS_OUT,"10");
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void skipInvalidParameter() {
        when(carrierService.getScacCodes()).thenReturn(carrierScacCodes);
        when(geographyClient.getGeoLocationDataByCode(AUMEL)).thenReturn(Optional.of(AUMEL_GEO));
        when(geographyClient.getGeoLocationDataByCode(USNYC)).thenReturn(Optional.of(USNYC_GEO));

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
        userRequestParams.addFirst(SharedConstants.SEARCH_DATE_TYPE, INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void invalidSearchDateValue() {
        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst(SharedConstants.SEARCH_DATE, INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void invalidNearbyPortFlag() {
        String INVALID = "INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst(SharedConstants.INCLUDE_NEARBY_ORIGIN_PORTS, INVALID);
        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT.getErrorMessage();
        try {
            userSearchRequestValidator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(e.getErrorMessage(), message);
        }
    }

    @Test
    public void skipInvalidScas() {
        when(carrierService.getScacCodes()).thenReturn(carrierScacCodes);
        when(geographyClient.getGeoLocationDataByCode(AUMEL)).thenReturn(Optional.of(AUMEL_GEO));
        when(geographyClient.getGeoLocationDataByCode(USNYC)).thenReturn(Optional.of(USNYC_GEO));

        String INVALID = " , INVALID";
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        String scacs = userRequestParams.getFirst(SharedConstants.SCACS);
        scacs = scacs + INVALID;
        userRequestParams.addFirst(SharedConstants.SCACS, scacs);
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);
        Set<String> validScacs = SharedUtil.getValueFromMap(SharedConstants.ENRICH_SCAC_CODE_SET, result);
        assertEquals(2, validScacs.size());
        assertTrue(validScacs.contains(TestHelper.CMDU));
        assertTrue(validScacs.contains(TestHelper.SUDU));
    }

    /**
     * Defaults to all scacs, when no scacs are provided
     */
    @Test
    public void noScacs() {
        when(carrierService.getScacCodes()).thenReturn(carrierScacCodes);
        when(geographyClient.getGeoLocationDataByCode(AUMEL)).thenReturn(Optional.of(AUMEL_GEO));
        when(geographyClient.getGeoLocationDataByCode(USNYC)).thenReturn(Optional.of(USNYC_GEO));

        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.remove(SharedConstants.SCACS);
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);

        Set<String> validScacs = SharedUtil.getValueFromMap(SharedConstants.ENRICH_SCAC_CODE_SET, result);
        assertEquals(3, validScacs.size());
        assertTrue(validScacs.contains(TestHelper.CMDU));
        assertTrue(validScacs.contains(TestHelper.SUDU));
        assertTrue(validScacs.contains(TestHelper.MAEU));
    }

    /**
     * CNHSA as origin results in CNSHA and CNSGH un locations codes in set of Origin Ports
     * USNYC in port group results in USNYC and USEWR un locations codes in set of Destination Ports
     */
    @Test
    public void additionalLocCodes() {
        when(carrierService.getScacCodes()).thenReturn(carrierScacCodes);
        when(geographyClient.getGeoLocationDataByCode(CNSHA)).thenReturn(Optional.of(CNSHA_GEO));
        when(geographyClient.getGeoLocationDataByCode(USNYC)).thenReturn(Optional.of(USNYC_GEO));

        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst( SharedConstants.ORIGIN_PORT, CNSHA);
        userRequestParams.addFirst( SharedConstants.INCLUDE_NEARBY_DESTINATION_PORTS, "true");
        UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
        Map<String, Object>  result = validator.validate(userRequestParams);

        assertEquals(new HashSet<>(Arrays.asList(CNSHA, CNSGH)), ((Set)result.get(SharedConstants.ENRICH_ORIGIN_UNLOC_SET)));
        assertEquals(new HashSet<>(Arrays.asList(USNYC, USEWR)), ((Set)result.get(SharedConstants.ENRICH_DESTINATION_UNLOC_SET)));
    }

    @Test
    public void invalidPort() {
        when(carrierService.getScacCodes()).thenReturn(carrierScacCodes);
        when(geographyClient.getGeoLocationDataByCode(CNSHA)).thenReturn(Optional.empty());

        String message = MercuryOSRequestException.MER_OSREQ_EX.INVALID_ORIGIN.getErrorMessage();
        MultivaluedMap<String, String> userRequestParams = createQueryParam();
        userRequestParams.addFirst( SharedConstants.ORIGIN_PORT, CNSHA);
        try {
            UserSearchRequestValidator validator  = new UserSearchRequestValidator(carrierService, geographyClient, config);
            validator.validate(userRequestParams);
            fail("Exception not thrown");
        } catch (MercuryOSRequestException e) {
            assertEquals(message, e.getErrorMessage());
        }

    }

    private MultivaluedMap<String, String>  createQueryParam() {
        MultivaluedMap<String, String> userRequestParams = new MultivaluedHashMap<>();
        userRequestParams.add( SharedConstants.ORIGIN_PORT, TestHelper.AUMEL);
        userRequestParams.add( SharedConstants.DESTINATION_PORT, TestHelper.USNYC);
        userRequestParams.add( SharedConstants.SEARCH_DATE, "2019-01-01");
        userRequestParams.add( SharedConstants.SEARCH_DATE_TYPE, SearchDateType.ByDepartureDate.name());
        userRequestParams.add( SharedConstants.WEEKS_OUT, "5");
        userRequestParams.add( SharedConstants.INCLUDE_NEARBY_ORIGIN_PORTS, "false");
        userRequestParams.add( SharedConstants.INCLUDE_NEARBY_DESTINATION_PORTS, "false");
        userRequestParams.add( SharedConstants.DIRECT_ONLY, "false");
        userRequestParams.add( SharedConstants.SCACS, TestHelper.SUDU + "," + TestHelper.CMDU);
        return userRequestParams;
    }
}
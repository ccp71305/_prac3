package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.ContractPartyIdentificator;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.PartyIdentificator;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InttraRoutingRequestValidatorHapagLloydTest {

    public static final String IS_REQUIRED = " is Required";

    private GeographyClient geographyClient;

    private ContainerTypeClient containerTypeClient;

    private ContainerValidator containerValidator;

    private LocationValidator locationValidator;

    private InttraRoutingRequestValidatorHapagLloyd validator;

    private RoutingsRequest request;

    private List<String> validationErrors;

    private InttraPrincipal actor;

    private Geography location;

    @Before
    public void setUp() throws Exception {

        geographyClient = Mockito.mock(GeographyClient.class);
        containerTypeClient = Mockito.mock(ContainerTypeClient.class);
        request = new RoutingsRequest();
        validationErrors = new ArrayList<>();
        containerValidator = new ContainerValidator(containerTypeClient);
        locationValidator = new LocationValidator(geographyClient);
        validator = new InttraRoutingRequestValidatorHapagLloyd(
                containerValidator, locationValidator, new DateValidator());
    }

    @Test
    public void validateScacCode() {
        request.setScacCode("ABC");
        validator.validateRoutingsRequest(request, validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.INVALID_SCAC_CODE_LENGTH));

        validationErrors.clear();
        request.setScacCode(null);
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL));

        validationErrors.clear();
        request.setScacCode("AB C");
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.INVALID_SCAC_CODE));
    }

    @Test
    public void validateContractParty() {
        request.setScacCode("HLCU");
        request.setContractPartyIdentificator(null);
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_IS_REQUIRED));

        PartyIdentificator identificator = new PartyIdentificator();
        validationErrors.clear();
        request.setContractPartyIdentificator(identificator);
        validator.validateRoutingsRequest(request, validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED));

        validationErrors.clear();
        identificator.setName(" ");
        identificator.setSupplement("");
        request.setContractPartyIdentificator(identificator);
        validator.validateRoutingsRequest(request, validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED));


        validationErrors.clear();
        identificator.setName("HAPAGL");
        identificator.setSupplement("123");
        request.setContractPartyIdentificator(identificator);
        validator.validateRoutingsRequest(request, validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED));
        Assert.assertFalse(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED));

        validationErrors.clear();
        identificator.setName("HAPAGL");
        identificator.setSupplement("123");
        request.setContractPartyIdentificator(identificator);
        validator.validateRoutingsRequest(request, validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED));
        Assert.assertFalse(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED));
    }

    @Test
    public void testLocations() {
        location = new Geography();
        location.setLocationId(123);

        request.setScacCode("HLCU");
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Origin is Required"));
        Assert.assertTrue(validationErrors.contains("Destination is Required"));


        validationErrors.clear();
        request.setOrigin("INCOK");
        Mockito.when(geographyClient.getLocationByUncode(request.getOrigin())).thenReturn(location);
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains("Origin is Required"));
        Assert.assertTrue(validationErrors.contains("Destination is Required"));

        validationErrors.clear();
        request.setDestination("INCOK");
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains("Origin is Required"));
        Assert.assertFalse(validationErrors.contains("Destination is Required"));

        validationErrors.clear();
        request.setOrigin("INCOKK");
        request.setDestination("USNYCCC");
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Origin has an invalid value INCOKK"));
        Assert.assertTrue(validationErrors.contains("Destination has an invalid value USNYCCC"));
    }

    @Test
    public void validateTimeRange() {
        request.setTimeRange(0);
        validationErrors.clear();
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.INVALID_TIME_RANGE));

        request.setTimeRange(-1);
        validationErrors.clear();
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.INVALID_TIME_RANGE));

        request.setTimeRange(1);
        validationErrors.clear();
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertFalse(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.INVALID_TIME_RANGE));


    }

    @Test
    public void testDates() {

        request.setScacCode("HLCU");
        request.setOrigin("INCOK");
        request.setDestination("USNYC");

        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        validationErrors.stream().forEach(error -> Assert.assertFalse(error.contains("Date value ")));

        validationErrors.clear();
        request.setEarliestDeparture("12-12-2021");
        request.setLatestArrival("12-12-2021");
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Date value '12-12-2021' for field 'Earliest Departure' is " +
                "invalid due to - Text '12-12-2021' could not be parsed at index 0"));
        Assert.assertTrue(validationErrors.contains("Date value '12-12-2021' for field 'Latest Arrival' is " +
                "invalid due to - Text '12-12-2021' could not be parsed at index 0"));

        validationErrors.clear();
        request.setEarliestDeparture(LocalDate.now().plusDays(1).format(DateValidator.DATE_FORMAT));
        request.setLatestArrival(LocalDate.now().plusDays(1).format(DateValidator.DATE_FORMAT));
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertNotNull(validationErrors);
        validationErrors.stream().forEach(error -> Assert.assertFalse(error.contains("Date value ")));
    }

    @Test
    public void testMandatoryFields() {

        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setIsoCode("22G0");
        container.setQuantity(1);
        containers.add(container);

        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertEquals(11, validationErrors.size());
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.ORIGIN + IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.DESTINATION + IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.EXPORT_HAULAGE
                + IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.IMPORT_HAULAGE
                + IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.DIRECT_ROUTES_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.HAZARDOUS_CARGO_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.REEFER_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.OUT_OF_GAUGE_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(ContainerValidator.CONTAINER_IS_REQUIRED));

        PartyIdentificator identificator = new PartyIdentificator();
        identificator.setName("HAPAGL");
        identificator.setSupplement("123");

        request.setContractPartyIdentificator(identificator);
        request.setScacCode("HLCU");
        request.setContractPartyIdentificator(identificator);
        request.setOrigin("INCOK");
        request.setDestination("USNYC");
        request.setExportHaulage(MovementType.DoorToPort);
        request.setImportHaulage(MovementType.DoorToDoor);
        request.setOnlyDirectRoutes(true);
        request.setIsHazardous(false);
        request.setIsReefer(true);
        request.setIsOutOfGauge(false);
        request.setContainerDetails(containers);
        validationErrors.clear();
        location = new Geography();
        location.setLocationId(123);
        Mockito.when(geographyClient.getLocationByUncode(Mockito.any())).thenReturn(location);
        Mockito.when(containerTypeClient.getContainerType("22G0")).thenReturn(new ContainerType());
        validator.validateRoutingsRequest(request, validationErrors);
        Assert.assertTrue(validationErrors.isEmpty());
    }

    @Test
    public void testValidate() {

        try {
            validator.validate(null, null);
        } catch (WebApplicationException we) {
            Assert.assertTrue(we.getMessage().contains("Invalid Routing Request, request cannot be null"));
        }

        try {
            validator.validate(request, null);
        } catch (WebApplicationException we) {
            Assert.assertEquals(Integer.valueOf(11), Integer.valueOf(we.getMessage().split(",").length));
        }
    }
}

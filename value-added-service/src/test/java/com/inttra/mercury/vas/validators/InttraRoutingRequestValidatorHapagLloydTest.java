package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.Container;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
        request = new RoutingsRequest();;
        validationErrors = new ArrayList<>();
        containerValidator = new ContainerValidator(containerTypeClient);
        locationValidator = new LocationValidator(geographyClient);
        validator = new InttraRoutingRequestValidatorHapagLloyd(
                 containerValidator, locationValidator, new DateValidator());
    }

    @Test
    public void validateScacCode() {
        request.setScacCode("ABC");
        validator.validateRoutingsRequest(request,validationErrors);

        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(validator.INVALID_SCAC_CODE_LENGTH));

        validationErrors.clear();
        request.setScacCode(null);
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(validator.SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL));

        validationErrors.clear();
        request.setScacCode("AB C");
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains(validator.INVALID_SCAC_CODE));
    }

    @Test
    public void testLocations(){
        location = new Geography();
        location.setLocationId(123);

        request.setScacCode("HLCU");
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Origin is required"));
        Assert.assertTrue(validationErrors.contains("Destination is required"));


        validationErrors.clear();
        request.setOrigin("INCOK");
        Mockito.when(geographyClient.getLocationByUncode(request.getOrigin())).thenReturn(location);
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains("Origin is required"));
        Assert.assertTrue(validationErrors.contains("Destination is required"));

        validationErrors.clear();
        request.setDestination("INCOK");
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertFalse(validationErrors.contains("Origin is required"));
        Assert.assertFalse(validationErrors.contains("Destination is required"));

        validationErrors.clear();
        request.setOrigin("INCOKK");
        request.setDestination("USNYCCC");
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("origin has an invalid value INCOKK"));
        Assert.assertTrue(validationErrors.contains("destination has an invalid value USNYCCC"));
    }

    @Test
    public void testDates(){

        request.setScacCode("HLCU");
        request.setOrigin("INCOK");
        request.setDestination("USNYC");

        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        validationErrors.stream().forEach(error -> Assert.assertFalse(error.contains("Date value ")));

        validationErrors.clear();
        request.setEarliestDeparture("12-12-2021");
        request.setLatestArrival("12-12-2021");
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Date value '12-12-2021' for field 'Earliest Departure' is " +
                "invalid due to - Text '12-12-2021' could not be parsed at index 0"));
        Assert.assertTrue(validationErrors.contains("Date value '12-12-2021' for field 'Latest Arrival' is " +
                "invalid due to - Text '12-12-2021' could not be parsed at index 0"));

        validationErrors.clear();
        String dateString = LocalDate.now().minusDays(1).format(DateValidator.DATE_FORMAT).toString();
        request.setEarliestDeparture(dateString);
        request.setLatestArrival(dateString);
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.contains("Date value '"+dateString+"' for field 'Earliest Departure' " +
                "cannot be in past"));
        Assert.assertTrue(validationErrors.contains("Date value '"+dateString+"' for field 'Latest Arrival' cannot " +
                "be in past"));

        validationErrors.clear();
        request.setEarliestDeparture(LocalDate.now().plusDays(1).format(DateValidator.DATE_FORMAT));
        request.setLatestArrival(LocalDate.now().plusDays(1).format(DateValidator.DATE_FORMAT));
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertNotNull(validationErrors);
        validationErrors.stream().forEach(error -> Assert.assertFalse(error.contains("Date value ")));
    }

    @Test
    public void testMandatoryFields(){

        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setIsoCode("22G0");
        container.setQuantity(1);
        containers.add(container);

        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertEquals(10, validationErrors.size());
        Assert.assertTrue(validationErrors.contains(validator.SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.ORIGIN+ IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.DESTINATION+IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.EXPORT_HAULAGE
                +IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(InttraRoutingRequestValidatorHapagLloyd.IMPORT_HAULAGE
                +IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(validator.DIRECT_ROUTES_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(validator.HAZARDOUS_CARGO_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(validator.REEFER_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(validator.OUT_OF_GAUGE_INFORMATION_IS_REQUIRED));
        Assert.assertTrue(validationErrors.contains(ContainerValidator.CONTAINER_IS_REQUIRED));

        request.setScacCode("HLCU");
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
        validator.validateRoutingsRequest(request,validationErrors);
        Assert.assertTrue(validationErrors.isEmpty());
    }
}

package com.inttra.mercury.vas.validators;

import static com.inttra.mercury.vas.validators.ContainerValidator.CONTAINER_QUANTITY_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.PLACE_OF_DELIVERY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class InttraValueAddedServiceRequestValidatorForHapaglloydTest {

    @Mock
    private GeographyClient geographyClient;

    @Mock
    private ContainerTypeClient containerTypeClient;

    private ContainerValidator containerValidator;

    @Mock
    private LocationValidator locationValidator;

    private InttraValueAddedServiceRequestValidatorForHapaglloyd inttraVasRequestValidatorForHL;


    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        containerValidator = new ContainerValidator(containerTypeClient);
        //locationValidator = new LocationValidator(geographyClient);

        inttraVasRequestValidatorForHL = new InttraValueAddedServiceRequestValidatorForHapaglloyd(
                locationValidator, containerValidator, new DateValidator());
    }

    @Test
    public void validateDate() {
        String date = "20211494";
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals("Date value '20211494' is invalid due to - Text '20211494' could not be parsed at index 0", errorMessages.get(0));

        String date1 = "2021-11-24";
        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date1, errorMessages);
        assertEquals(0, errorMessages.size());
    }

    @Test
    public void validateLocation() {
        List<String> errorMessages = new ArrayList<>();
        LocationValidator locationValidator = new LocationValidator(geographyClient);
         inttraVasRequestValidatorForHL = new InttraValueAddedServiceRequestValidatorForHapaglloyd(
                locationValidator, containerValidator, new DateValidator());
        inttraVasRequestValidatorForHL.validateLocation(null, PLACE_OF_DELIVERY, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals("Place Of Delivery is Required", errorMessages.get(0));

        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateLocation("XYZA", PLACE_OF_DELIVERY, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals("Place Of Delivery has an invalid value XYZA", errorMessages.get(0));
    }

    @Test
    public void validateMandatoryRoutingFields() {
        List<String> errorMessages = new ArrayList<>();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals(ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED, errorMessages.get(0));

        inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        errorMessages = new ArrayList<>();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraValueAddedServiceRequest.setDepartureDate("2021-03-21");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        assertEquals(0, errorMessages.size());

    }

    @Test
    public void validateContainerType() {

        ValueAddedServiceRequest request = new ValueAddedServiceRequest();
        List<String> errorMessages = new ArrayList<>();
        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setIsoCode(null);
        container.setQuantity(1);
        containers.add(container);

        request.setContainers(containers);
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals("Container Type 'null' is invalid or missing", errorMessages.get(0));

        errorMessages.clear();
        container.setIsoCode("22G0");
        Mockito.when(containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(new ContainerType());
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        assertEquals(0, errorMessages.size());
    }

    @Test
    public void validateContainerQuantity() {
        ValueAddedServiceRequest request = new ValueAddedServiceRequest();
        List<String> errorMessages = new ArrayList<>();
        List<Container> containers = new ArrayList<>();
        Container container = new Container();

        container.setIsoCode("22G0");
        containers.add(container);
        request.setContainers(containers);
        Mockito.when(containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(new ContainerType());
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals(CONTAINER_QUANTITY_IS_REQUIRED, errorMessages.get(0));

        errorMessages.clear();
        container.setQuantity(-1);
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        assertEquals(1, errorMessages.size());
        assertEquals("Invalid Container quantity -1", errorMessages.get(0));

        errorMessages.clear();
        container.setQuantity(10);
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        assertEquals(0, errorMessages.size());
    }

    @Test
    public void validate_shouldThrowException_whenRequestIsNull() {
        WebApplicationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                WebApplicationException.class,
                () -> inttraVasRequestValidatorForHL.validate(null, null)
        );
        assertEquals("INTTRA VAS Request cannot be null", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    public void validate_shouldThrowException_whenLocationIsInvalid() {
        ValueAddedServiceRequest request = new ValueAddedServiceRequest();
        request.setPlaceOfReceipt(null);
        request.setPlaceOfDelivery(null);
        request.setDepartureDate("2021-11-24");
        request.setLatestDeliveryDate("2021-12-01");
        request.setVoyageNumber("V123");
        Mockito.doAnswer(invocation -> {
            List<String> errorMessages = invocation.getArgument(2);
            errorMessages.add("Place Of Receipt is Required");
            return null;
        }).when(locationValidator).validateLocation(Mockito.isNull(), Mockito.eq("Place Of Receipt"), Mockito.anyList());

        Mockito.doAnswer(invocation -> {
            List<String> errorMessages = invocation.getArgument(2);
            errorMessages.add("Place Of Delivery is Required");
            return null;
        }).when(locationValidator).validateLocation(Mockito.isNull(), Mockito.eq("Place Of Delivery"), Mockito.<List<String>>any());

        WebApplicationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                WebApplicationException.class,
                () -> inttraVasRequestValidatorForHL.validate(request, null)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    public void validate_shouldThrowException_whenDateIsInvalid() {
        ValueAddedServiceRequest request = new ValueAddedServiceRequest();
        request.setPlaceOfReceipt("USNYC");
        request.setPlaceOfDelivery("USEWR");
        request.setDepartureDate("20211494");
        request.setLatestDeliveryDate(null);
        request.setVoyageNumber(null);

        Mockito.doNothing().when(locationValidator).validateLocation(Mockito.anyString(), Mockito.anyString(), Mockito.anyList());

        WebApplicationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                WebApplicationException.class,
                () -> inttraVasRequestValidatorForHL.validate(request, null)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    public void validate_shouldNotThrowException_whenRequestIsValid() {
        ValueAddedServiceRequest request = new ValueAddedServiceRequest();
        request.setPlaceOfReceipt("USNYC");
        request.setPlaceOfDelivery("USEWR");
        request.setDepartureDate("2021-11-24");
        request.setLatestDeliveryDate("2021-12-01");
        request.setVoyageNumber("V123");

        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setIsoCode("22G0");
        container.setQuantity(1);
        containers.add(container);
        request.setContainers(containers);

        Mockito.when(containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(new ContainerType());
        Mockito.doNothing().when(locationValidator).validateLocation(Mockito.anyString(), Mockito.anyString(), Mockito.anyList());

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> inttraVasRequestValidatorForHL.validate(request, null));
    }
}

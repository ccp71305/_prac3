package com.inttra.mercury.vas.validators;

import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.vas.validators.ContainerValidator.CONTAINER_QUANTITY_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.PLACE_OF_DELIVERY;

public class InttraValueAddedServiceRequestValidatorForHapaglloydTest {

    @Mock
    private GeographyClient geographyClient;

    @Mock
    private ContainerTypeClient containerTypeClient;

    private ContainerValidator containerValidator;

    private LocationValidator locationValidator;

    private InttraValueAddedServiceRequestValidatorForHapaglloyd inttraVasRequestValidatorForHL;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        containerValidator = new ContainerValidator(containerTypeClient);
        locationValidator = new LocationValidator(geographyClient);

        inttraVasRequestValidatorForHL = new InttraValueAddedServiceRequestValidatorForHapaglloyd(
                locationValidator, containerValidator, new DateValidator());
    }


    @Test
    public void validateDate() {
        String date = "20211494";
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date, errorMessages);
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), "Date value '20211494' is invalid due to - Text '20211494' could not be parsed at index 0");


        String date1 = "2021-11-24";
        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date1, errorMessages);
        Assert.assertEquals(errorMessages.size(), 0);
    }

    @Test
    public void validateLocation() {
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateLocation(null, PLACE_OF_DELIVERY, errorMessages);
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), "Place Of Delivery is Required");

        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateLocation("XYZA", PLACE_OF_DELIVERY, errorMessages);
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), "Place Of Delivery has an invalid value XYZA");
    }

    @Test
    public void validateMandatoryRoutingFields() {
        List<String> errorMessages = new ArrayList<>();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED);

        inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        errorMessages = new ArrayList<>();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraValueAddedServiceRequest.setDepartureDate("2021-03-21");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        Assert.assertEquals(errorMessages.size(), 0);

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
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), "Container Type 'null' is invalid or missing");

        errorMessages.clear();
        container.setIsoCode("22G0");
        Mockito.when(containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(new ContainerType());
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        Assert.assertEquals(errorMessages.size(), 0);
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
        Assert.assertEquals( 1,errorMessages.size());
        Assert.assertEquals( CONTAINER_QUANTITY_IS_REQUIRED,errorMessages.get(0));


        errorMessages.clear();
        container.setQuantity(-1);
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        Assert.assertEquals(errorMessages.size(), 1);
        Assert.assertEquals(errorMessages.get(0), "Invalid Container quantity -1");

        errorMessages.clear();
        container.setQuantity(10);
        inttraVasRequestValidatorForHL.validateContainers(request, errorMessages);
        Assert.assertEquals(errorMessages.size(), 0);
    }
}

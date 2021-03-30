package com.inttra.mercury.vas.validators;

import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.CONTAINER_QUANTITY_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED;
import static com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd.PLACE_OF_DELIVERY;

public class InttraValueAddedServiceRequestValidatorForHapaglloydTest {
    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private ContainerTypeClient containerTypeClient;

    private InttraValueAddedServiceRequestValidatorForHapaglloyd inttraVasRequestValidatorForHL;
    @Before
    public void setUp() throws Exception {
        inttraVasRequestValidatorForHL = new InttraValueAddedServiceRequestValidatorForHapaglloyd(
                geographyClient,
                containerTypeClient);
    }


    @Test
    public void validateDate() {
        String date = "20211494";
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), "Date value '20211494' is invalid due to - Text '20211494' could not be parsed at index 0");


        String date1 = "2021-11-24";
        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateDate(date1, errorMessages);
        Assert.assertEquals(errorMessages.size() , 0);
    }

    @Test
    public void validateLocation() {
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateLocation(null, PLACE_OF_DELIVERY, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), "Place Of Delivery is required");

        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateLocation("XYZA", PLACE_OF_DELIVERY, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), "Place Of Delivery has an invalid value XYZA");
    }

    @Test
    public void validateMandatoryRoutingFields() {
        List<String> errorMessages = new ArrayList<>();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED);

        inttraValueAddedServiceRequest = new ValueAddedServiceRequest();
        errorMessages = new ArrayList<>();
        inttraValueAddedServiceRequest.setPlaceOfReceipt("USNYC");
        inttraValueAddedServiceRequest.setPortOfDischarge("USEWR");
        inttraValueAddedServiceRequest.setDepartureDate("2021-03-21");
        inttraVasRequestValidatorForHL.validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        Assert.assertEquals(errorMessages.size() , 0);

    }


    @Test
    public void validateContainerType() {
        Container container = new Container();
        container.setIsoCode(null);
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateContainerType(container.getIsoCode(), errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), "Container Type 'null' is invalid or missing");

        container = new Container();
        container.setIsoCode("22G0");
        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateContainerType(container.getIsoCode(), errorMessages);
        Assert.assertEquals(errorMessages.size() , 0);
    }

    @Test
    public void validateContainerQuantity() {
        List<String> errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateContainerQuantity(null, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), CONTAINER_QUANTITY_IS_REQUIRED);


        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateContainerQuantity(-1, errorMessages);
        Assert.assertEquals(errorMessages.size() , 1);
        Assert.assertEquals(errorMessages.get(0), "Invalid Container quantity -1");

        errorMessages = new ArrayList<>();
        inttraVasRequestValidatorForHL.validateContainerQuantity(10, errorMessages);
        Assert.assertEquals(errorMessages.size() , 0);
    }
}

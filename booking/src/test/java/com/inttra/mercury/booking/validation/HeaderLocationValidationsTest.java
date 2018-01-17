package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransaction;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.util.MessageSupport;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType.PlaceOfDelivery;
import static com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType.PlaceOfReceipt;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingCancellation;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingRequest;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.UNLOC;

public class HeaderLocationValidationsTest {

    private Validator validator;
    private MessageSupport messages;
    private HeaderLocationValidations validations;
    private BookingDetailDao bookingDetailDao;
    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;

    @Before
    public void setUp(){
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        messages = new MessageSupport("LocationValidations");
        bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        validations = new HeaderLocationValidations(bookingDetailDao);
        bookingRequestContract = new BookingRequestContract();
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @After
    public void tearDown() {}

    @Test
    public void comparePlaceOfReceiptPlaceOfDelivery() {
        BRTransactionLocation brTransactionLocation1 = new BRTransactionLocation();
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocation1.setLocationType(PlaceOfReceipt);
        brTransactionLocation1.setIdentifierType(UNLOC);
        brTransactionLocation1.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation1);
        BRTransactionLocation brTransactionLocation2 = new BRTransactionLocation();
        brTransactionLocation2.setLocationType(PlaceOfDelivery);
        brTransactionLocation2.setIdentifierType(UNLOC);
        brTransactionLocation2.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation2);

        BRTransaction brTransaction = new BRTransaction();
        brTransaction.setTransactionLocations(brTransactionLocations);
        bookingRequestContract.setTransaction(brTransaction);
        List<ValidationError> errors =
                validations.comparePlaceOfReceiptPlaceOfDelivery(bookingRequestContract,validationContext);
            Assert.assertNotNull(errors);
            Assert.assertEquals(errors.size(), 1);
            Assert.assertEquals(errors.get(0).getKey(), "LV-1");
            System.out.println(errors.iterator().next().getMessage());
        }

    @Test
    public void checkLocationTypeCount() {
        BRTransactionLocation brTransactionLocation1 = new BRTransactionLocation();
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocation1.setLocationType(PlaceOfReceipt);
        brTransactionLocation1.setIdentifierType(UNLOC);
        brTransactionLocation1.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation1);
        BRTransactionLocation brTransactionLocation2 = new BRTransactionLocation();
        brTransactionLocation2.setLocationType(PlaceOfReceipt);
        brTransactionLocation2.setIdentifierType(UNLOC);
        brTransactionLocation2.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation2);
        BRTransaction brTransaction = new BRTransaction();
        brTransaction.setTransactionLocations(brTransactionLocations);
        bookingRequestContract.setTransaction(brTransaction);
        List<ValidationError> errors =
                validations.checkLocationTypeCount(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-2");
        System.out.println(errors.iterator().next().getMessage());

    }

    @Test
    public void checkEmptyPlaceOfReceipt() {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        BRTransaction brTransaction = BRTransaction.builder()
                .transactionLocations(brTransactionLocations).build();
        bookingRequestContract.setTransaction(brTransaction);
        bookingRequestContract.setBookingState(BookingRequest);
        List<ValidationError> errors =
                validations.placeOfReceiptIsRequired(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-3");
        System.out.println(errors.iterator().next().getMessage());

        bookingRequestContract.setBookingState(BookingCancellation);
        errors = validations.placeOfReceiptIsRequired(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
        System.out.println("Place of Receipt is not required for Booking Cancellation");
    }

    @Test
    public void checkEmptyPlaceOfDelivery() {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        BRTransaction brTransaction = BRTransaction.builder()
                .transactionLocations(brTransactionLocations).build();
        bookingRequestContract.setTransaction(brTransaction);
        bookingRequestContract.setBookingState(BookingRequest);
        List<ValidationError> errors =
                validations.placeOfDeliveryIsRequired(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-4");
        System.out.println(errors.iterator().next().getMessage());

        bookingRequestContract.setBookingState(BookingCancellation);
        errors = validations.placeOfDeliveryIsRequired(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
        System.out.println("Place of Delivery is not required for Booking Cancellation");
    }
}
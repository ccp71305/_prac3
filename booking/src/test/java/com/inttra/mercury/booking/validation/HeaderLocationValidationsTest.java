package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.service.BookingServiceTest;
import com.inttra.mercury.booking.util.MessageSupport;
import org.junit.Assert;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingRequest;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.PartnerAlias;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.UNLOC;
import static com.inttra.mercury.booking.model.request.types.BRTransactionLocationType.GoodsOrigin;
import static com.inttra.mercury.booking.model.request.types.BRTransactionLocationType.PlaceOfDelivery;
import static com.inttra.mercury.booking.model.request.types.BRTransactionLocationType.PlaceOfReceipt;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingRequest;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.UNLOC;

public class HeaderLocationValidationsTest {

    private Validator validator;
    private MessageSupport messages;
    private HeaderLocationValidations validations;
    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;

    @Before
    public void setUp(){
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        messages = new MessageSupport("LocationValidations");
        validations = new HeaderLocationValidations();
        bookingRequestContract = new BookingRequestContract();
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @After
    public void tearDown() {}

    @Test
    public void comparePlaceOfReceiptPlaceOfDelivery() {
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        System.out.println("Comparison skipped for null");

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
        bookingRequestContract.setTransactionLocations(brTransactionLocations);

        errors = validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-1")).collect(Collectors.toList());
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
        BRTransactionLocation brTransactionLocation3 = new BRTransactionLocation();
        brTransactionLocation3.setLocationType(PlaceOfDelivery);
        brTransactionLocation3.setIdentifierType(UNLOC);
        brTransactionLocation3.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation3);

        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-2")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(),1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-2");
        System.out.println(errors.iterator().next().getMessage());

    }

    @Test
    public void checkEmptyPlaceOfReceipt() {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        brTransactionLocation.setLocationType(PlaceOfDelivery);
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-3")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-3");
        System.out.println(errors.iterator().next().getMessage());
    }

    @Test
    public void checkEmptyPlaceOfDelivery() {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        brTransactionLocation.setLocationType(PlaceOfReceipt);
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);

        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        bookingRequestContract.setBookingState(BookingRequest);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-4")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "LV-4");
        System.out.println(errors.get(0).getMessage());
    }

    @Test
    public void invalidUNLOC() throws Exception {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        brTransactionLocation.setLocationType(GoodsOrigin);
        brTransactionLocation.setIdentifierType(UNLOC);
        brTransactionLocation.setIdentifierValue("111111");
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        BookingServiceTest bookingServiceTest = new BookingServiceTest();
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-5")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        System.out.println(errors.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441);
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-5")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }


    @Test
    public void invalidAlias() throws Exception {
        BRTransactionLocation brTransactionLocation = new BRTransactionLocation();
        brTransactionLocation.setLocationType(GoodsOrigin);
        brTransactionLocation.setIdentifierType(PartnerAlias);
        brTransactionLocation.setIdentifierValue("111111");
        List<BRTransactionLocation> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        BookingServiceTest bookingServiceTest = new BookingServiceTest();
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-6")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        System.out.println(errors.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441);
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getKey().equals("LV-6")).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }
}
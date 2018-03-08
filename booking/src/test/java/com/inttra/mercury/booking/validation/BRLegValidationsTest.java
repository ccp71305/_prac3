package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRLeg;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingServiceTest;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class BRLegValidationsTest {

  private BRLegValidations validations;
  private BookingRequestContract bookingRequestContract;
  private ValidationContext validationContext;
  private BookingServiceTest bookingServiceTest;
  private ValidationService validationService;

  @BeforeTest
  public void setUp(){
    validations = new BRLegValidations();
      BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
      validationContext = Mockito.mock(ValidationContext.class);
    bookingServiceTest = new BookingServiceTest();
  }

  @Test
  public void countBRLegDateType() {
      LocationDate locationDate1 = new LocationDate();
      locationDate1.setType(LocationDateType.EstimatedArrivalDate);
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setLocationDate(locationDate1);
      BRLeg brLeg1 = new BRLeg();
      brLeg1.setStartLocation(transportLocation1);
      brLeg1.setEndLocation(transportLocation1);
      List<BRLeg> brLegs = new ArrayList<>();
      brLegs.add(brLeg1);
      Mockito.when(bookingRequestContract.calcTrasnportLegs()).thenReturn(CollectionSupport.list(brLeg1));
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeBRLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(BRLegValidations.ERROR_215329)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
  }
}
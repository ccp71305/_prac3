package com.inttra.mercury.booking.rapidreservation.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.rapidreservation.model.Condition;
import com.inttra.mercury.booking.rapidreservation.model.Operator;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservationConfiguration;
import com.inttra.mercury.booking.rapidreservation.model.TargetType;
import com.inttra.mercury.booking.rapidreservation.model.ValueType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import java.util.Arrays;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RapidReservationServiceTest {

    @Mock
    private RapidReservationDao rapidReservationDao;
    private RapidReservationConfiguration rrConfigWithConditions;
    private RapidReservationConfiguration rrConfigNoRestriction;
    private final String carrierID = "999999";

  @BeforeMethod
  public void setUp() {

    Condition conditionA = Condition.builder()
            .targetType(TargetType.PLACE_OF_RECEIPT).operator(Operator.IN)
            .valueType(ValueType.COUNTRY_CODE).values(Arrays.asList("US","IN")).build();

      Condition conditionB = Condition.builder()
          .targetType(TargetType.BOOKER).operator(Operator.IN)
          .valueType(ValueType.INTTRA_COMPANY_ID).values(Arrays.asList("1000","2000")).build();

      rrConfigWithConditions = RapidReservationConfiguration.builder()
          .carrierId(carrierID)
          .configName(TestSupport.genRandomString("TEST_NAME_"))
          .suffix("SU")
          .prefix("PR")
          .conditionList(Arrays.asList(conditionA, conditionB))
          .range1(Range.builder().startingValue(100L).endingValue(200L).replenishAt(150L).build())
          .range2(Range.builder().startingValue(1000L).endingValue(2000L).replenishAt(150L).build())
          .build();

      rrConfigNoRestriction = RapidReservationConfiguration.builder()
          .carrierId(carrierID)
          .configName(TestSupport.genRandomString("TEST_NAME_"))
          .suffix("SU1")
          .prefix("PR2")
          .range1(Range.builder().startingValue(10000L).endingValue(200000L).replenishAt(150000L).build())
          .build();

  }

  @Test
  public void testCreateOrUpdateRapidReservationConfiguration() {}

  @Test
  public void testAddOrUpdateRange() {}

  @Test
  public void testGetRapidReservationConfigurationsForCarrier() {}

  @Test
  public void testGetCarrierReferenceNumber() {}
}
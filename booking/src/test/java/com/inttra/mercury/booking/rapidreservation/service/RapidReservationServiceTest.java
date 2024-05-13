package com.inttra.mercury.booking.rapidreservation.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.SubscriptionConditionEvaluator;
import com.inttra.mercury.booking.rapidreservation.model.Condition;
import com.inttra.mercury.booking.rapidreservation.model.Operator;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.TargetType;
import com.inttra.mercury.booking.rapidreservation.model.ValueType;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RapidReservationServiceTest {

  private final String carrierID = "999999";
  private RapidReservationDao rapidReservationDao;
  private RapidReservation rrConfigWithConditions;
  private RapidReservation rrConfigWithExhaustedRange;
  private RapidReservation rrConfigNoRestriction;
  private RapidReservationService rapidReservationService;
  private InttraPrincipal actor;
  private GeographyService geographyService;
  private NetworkParticipantService networkParticipantService;
  private EventLogger eventLogger;
  private SubscriptionConditionEvaluator subscriptionConditionEvaluator;

  @BeforeMethod
  public void setUp() {

    rapidReservationDao = mock(RapidReservationDao.class);
    geographyService = mock(GeographyService.class);
    networkParticipantService = mock(NetworkParticipantServiceImpl.class);
    eventLogger = mock(EventLogger.class);
    subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
    
    rapidReservationService = new RapidReservationService(rapidReservationDao, geographyService, networkParticipantService, eventLogger, subscriptionConditionEvaluator);
    actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

    Condition conditionA = Condition.builder().targetType(TargetType.PLACE_OF_RECEIPT)
            .operator(Operator.IN).valueType(ValueType.COUNTRY_CODE)
            .values(Arrays.asList("US", "IN").stream().collect(Collectors.toSet())).build();

    Condition conditionB = Condition.builder().targetType(TargetType.BOOKER).operator(Operator.IN)
            .valueType(ValueType.INTTRA_COMPANY_ID)
            .values(Arrays.asList("1000", "2000", "802441").stream().collect(Collectors.toSet()))
            .build();

    rrConfigWithConditions = RapidReservation.builder().inttraCompanyId(carrierID)
            .name(TestSupport.genRandomString("TEST_NAME_")).suffix("SU")
            .prefix("PR").conditionList(Arrays.asList(conditionA, conditionB))
            .range1(Range.builder().startingValue(1L).endingValue(100L).replenishAt(90L).build())
            .range2(Range.builder().startingValue(101L).endingValue(200L).replenishAt(150L).build())
            .build();

    rrConfigWithExhaustedRange = RapidReservation.builder().inttraCompanyId(carrierID)
            .name(TestSupport.genRandomString("TEST_NAME_")).suffix("SU")
            .prefix("PR").conditionList(Arrays.asList(conditionB)).lastUsedValue(210L)
            .range1(Range.builder().startingValue(201L).endingValue(250L).replenishAt(245L).build())
            .range2(Range.builder().startingValue(251L).endingValue(300L).replenishAt(290L).build())
            .build();

    rrConfigNoRestriction = RapidReservation.builder().inttraCompanyId(carrierID)
            .name(TestSupport.genRandomString("TEST_NAME_")).suffix("SU1").prefix("PR2")
            .range1(Range.builder().startingValue(300L).endingValue(1000L).replenishAt(950L).build())
            .paddingCharacter("0")
            .valueMaxLength(13)
            .build();

      when(rapidReservationDao.findByInttraCompanyId(carrierID))
          .thenReturn(Arrays.asList(rrConfigWithConditions, rrConfigNoRestriction, rrConfigWithExhaustedRange));

      when(rapidReservationDao.findByInttraCompanyId_Name(eq(carrierID), eq(rrConfigWithConditions.getName()))).thenReturn(Optional.of(rrConfigWithConditions));
      when(rapidReservationDao.findByInttraCompanyId_Name(eq(carrierID), eq(rrConfigNoRestriction.getName()))).thenReturn(Optional.of(rrConfigNoRestriction));
      when(rapidReservationDao.findByInttraCompanyId_Name(eq(carrierID), eq(rrConfigWithExhaustedRange.getName()))).thenReturn(Optional.of(rrConfigWithExhaustedRange));
  }

  @Test
  public void testCreateOrUpdateRapidReservation() {
      RapidReservation rrRequest = RapidReservation.builder().inttraCompanyId(rrConfigWithConditions.getInttraCompanyId())
          .name(TestSupport.genRandomString("TEST_NAME")).suffix("SU").prefix("PR")
          .conditionList(rrConfigWithConditions.getConditionList())
          .range1(Range.builder().startingValue(1001L).endingValue(2001L).replenishAt(1501L).build())
          .range2(Range.builder().startingValue(10002L).endingValue(20002L).replenishAt(15002L).build())
          .audit(new Audit(actor)).build();

    when(rapidReservationDao.save(rrRequest, DynamoDBMapperConfig.SaveBehavior.CLOBBER)).thenReturn(rrRequest);
    RapidReservation result = rapidReservationService.createOrUpdateRapidReservation(actor, rrRequest);
    Assert.assertNotNull(result);
    Assert.assertEquals(rrRequest, result);
  }

  @Test(expectedExceptions = {IllegalArgumentException.class})
  public void testCreateOrUpdateRapidReservation_Invalid() {
    RapidReservation rapidReservation = RapidReservation.builder()
        .inttraCompanyId(rrConfigWithConditions.getInttraCompanyId()).name(rrConfigWithConditions.getName())
        .suffix("SU").prefix("PR").conditionList(rrConfigWithConditions.getConditionList())
        .audit(new Audit(actor)).build();

    when(rapidReservationDao.save(rapidReservation)).thenReturn(rapidReservation);
    RapidReservation result = rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
  }

  @Test(expectedExceptions = {IllegalArgumentException.class}, expectedExceptionsMessageRegExp = "Range overlap exists.")
  public void testCreateOrUpdateRapidReservation_WithOverLappingRangeInRequest() {
    RapidReservation rapidReservation = RapidReservation.builder()
        .inttraCompanyId(rrConfigWithConditions.getInttraCompanyId()).name(rrConfigWithConditions.getName())
        .suffix("SU").prefix("PR").conditionList(rrConfigWithConditions.getConditionList())
        .range1(Range.builder().startingValue(8888L).endingValue(10000L).replenishAt(9900L).build())
        .range2(Range.builder().startingValue(8888L).endingValue(10000L).replenishAt(9900L).build())
        .audit(new Audit(actor)).build();

    when(rapidReservationDao.save(rapidReservation)).thenReturn(rapidReservation);
    rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
  }

  @Test(expectedExceptions = {IllegalArgumentException.class}, expectedExceptionsMessageRegExp = "Range overlap exists.")
  public void testCreateOrUpdateRapidReservation_WithOverLappingRangeInSystem() {
    RapidReservation rapidReservation = RapidReservation.builder()
        .inttraCompanyId(rrConfigWithConditions.getInttraCompanyId()).name(TestSupport.genRandomString("TEST_NAME_"))
        .suffix("SU").prefix("PR").conditionList(rrConfigWithConditions.getConditionList())
        .range1(Range.builder().startingValue(110L).endingValue(125L).replenishAt(120L).build())
        .audit(new Audit(actor)).build();

    when(rapidReservationDao.save(rapidReservation)).thenReturn(rapidReservation);
    RapidReservation result = rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
  }

    @Test(expectedExceptions = {IllegalArgumentException.class})
    public void testCreateOrUpdateRapidReservation_WithPaddingCharacterButNoMaxLength() {
        RapidReservation rapidReservation = RapidReservation.builder().inttraCompanyId(rrConfigWithConditions.getInttraCompanyId())
            .name(TestSupport.genRandomString("TEST_NAME")).suffix("SU").prefix("PR")
            .conditionList(rrConfigWithConditions.getConditionList())
            .range1(Range.builder().startingValue(1001L).endingValue(2001L).replenishAt(1501L).build())
            .range2(Range.builder().startingValue(10002L).endingValue(20002L).replenishAt(15002L).build())
            .paddingCharacter("0")
            .audit(new Audit(actor)).build();

        when(rapidReservationDao.save(rapidReservation)).thenReturn(rapidReservation);
        RapidReservation result = rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
    }

    @Test(expectedExceptions = {IllegalArgumentException.class})
    public void testCreateOrUpdateRapidReservation_WithMaxLengthButNoPaddingCharacter() {
        RapidReservation rapidReservation = RapidReservation.builder().inttraCompanyId(rrConfigWithConditions.getInttraCompanyId())
            .name(TestSupport.genRandomString("TEST_NAME")).suffix("SU").prefix("PR")
            .conditionList(rrConfigWithConditions.getConditionList())
            .range1(Range.builder().startingValue(1001L).endingValue(2001L).replenishAt(1501L).build())
            .range2(Range.builder().startingValue(10002L).endingValue(20002L).replenishAt(15002L).build())
            .valueMaxLength(30)
            .audit(new Audit(actor)).build();

        when(rapidReservationDao.save(rapidReservation)).thenReturn(rapidReservation);
        RapidReservation result = rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
    }

  @Test(expectedExceptions = {IllegalArgumentException.class}, expectedExceptionsMessageRegExp = "Range overlap exists.")
  public void testAddRange_WithRangeOverlap() {
    Range rangeNew = Range.builder().startingValue(110L).endingValue(125L).replenishAt(120L).build();
    String name = rrConfigWithConditions.getName();
    when(rapidReservationDao.findByInttraCompanyId_Name(carrierID, name)).thenReturn(Optional.ofNullable(rrConfigWithConditions));
    rapidReservationService.addRange(actor, carrierID, name, rangeNew);
  }

  @Test
  public void testAddRange() {
    Range rangeNew = Range.builder().startingValue(2880L).endingValue(89389L).replenishAt(89300L).build();
    RapidReservation rrExpected = RapidReservation.builder().inttraCompanyId(rrConfigWithConditions.getInttraCompanyId())
        .name(rrConfigWithConditions.getName()).suffix("SU").prefix("PR").conditionList(rrConfigWithConditions.getConditionList())
        .range1(rrConfigWithConditions.getRange2()).range2(rangeNew).audit(new Audit(actor))
        .build();

    String name = rrConfigWithConditions.getName();
    when(rapidReservationDao.save(rrConfigWithConditions,DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES)).thenReturn(rrExpected);
    when(rapidReservationDao.findByInttraCompanyId_Name(carrierID, name)).thenReturn(Optional.ofNullable(rrConfigWithConditions));
    RapidReservation result = rapidReservationService.addRange(actor, carrierID, name, rangeNew);
    Assert.assertNotNull(result);
    Assert.assertEquals(rrExpected, result);
  }
  
  @Test
  public void testAddRangeMultiple() {
	  
	  Range range1 = Range.builder().startingValue(100L).endingValue(199L).replenishAt(188L).build();
	  Range range2 = Range.builder().startingValue(200L).endingValue(299L).replenishAt(288L).build();
	  RapidReservation rapidReservation = RapidReservation.builder()
			  .range1(range1)
			  .range2(range2)
			  .name("name")
			  .inttraCompanyId("carrierId")
			  .prefix("PR")
			  .suffix("SU")
			  .lastUsedValue(123L)
			  .build();
	  
	  when(rapidReservationDao.save(any(RapidReservation.class), eq(DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES))).thenAnswer(new Answer<RapidReservation>() {
		@Override
		public RapidReservation answer(InvocationOnMock invocation) throws Throwable {
			return invocation.getArgument(0);
		}
	  });
	  
	  when(rapidReservationDao.findByInttraCompanyId_Name(any(), any())).thenReturn(Optional.of(rapidReservation));
	  
	  when(rapidReservationDao.findByInttraCompanyId(any())).thenReturn(CollectionSupport.list(rapidReservation));

	  Range range3 = Range.builder().startingValue(300L).endingValue(399L).replenishAt(388L).build();
	  RapidReservation result = rapidReservationService.addRange(actor, "carrierId", "name", range3);
	  
	  Assert.assertEquals(result.getRange1(), range2);
	  Assert.assertEquals(result.getRange2(), range3);
	  Assert.assertNull(result.getLastUsedValue());

      TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("carrierId").partyRole(PartyRole.Carrier.toString()).build();
      TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("bookerId").partyRole(PartyRole.Booker.toString()).build();
      EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .transactionPartyList(Arrays.asList(carrier, booker)).build();

      Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
      Assert.assertTrue(rrSeries.isPresent());
	  String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
	  Assert.assertNotNull(rapidReservationNumber);
	  Assert.assertEquals(rapidReservationNumber, "PR200SU");
	  
  }

  @Test
  public void testGetRapidReservationNumberInconsistentLastUsedValue() {
	  
	  Range range1 = Range.builder().startingValue(200L).endingValue(299L).replenishAt(288L).build();
	  Range range2 = Range.builder().startingValue(300L).endingValue(399L).replenishAt(388L).build();
	  RapidReservation rapidReservation = RapidReservation.builder()
			  .range1(range1)
			  .range2(range2)
			  .name("name")
			  .inttraCompanyId("carrierId")
			  .prefix("PR")
			  .suffix("SU")
			  .lastUsedValue(123L)
			  .build();
	  
	  when(rapidReservationDao.findByInttraCompanyId(eq("carrierId"))).thenReturn(CollectionSupport.list(rapidReservation));
	  when(rapidReservationDao.findByInttraCompanyId_Name(eq("carrierId"), eq("name"))).thenReturn(Optional.of(rapidReservation));
      TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("carrierId").partyRole(PartyRole.Carrier.toString()).build();
      TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("bookerId").partyRole(PartyRole.Booker.toString()).build();
      EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .transactionPartyList(Arrays.asList(carrier, booker)).build();

      Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
      Assert.assertTrue(rrSeries.isPresent());
      String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
	  
	  Assert.assertNotNull(rapidReservationNumber);
	  Assert.assertEquals(rapidReservationNumber, "PR200SU");

  }
  
  @Test
  public void testGetRapidReservationNumber_WithConditions() {
    String bookerID = "802441";
    Geography geography = Geography.builder().countryId(10).countryCode("US").build();
    TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierID).partyRole(PartyRole.Carrier.toString()).build();
    TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
    EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .transactionPartyList(Arrays.asList(carrier, booker))
          .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder().geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
          .build();
    Country country = Country.builder().identifiers(Arrays.asList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build();
    when(geographyService.getCountryById(Mockito.anyInt())).thenReturn(Optional.of(country));
    Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
    Assert.assertTrue(rrSeries.isPresent());
    String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
    Assert.assertNotNull(rapidReservationNumber);
    Assert.assertEquals(rapidReservationNumber, "PR1SU");
  }

  @Test
  public void testGetRapidReservationNumber_WithOpenSeries() {
    String bookerID = "8024412";
    Geography geography = Geography.builder().countryCode("US").build();
      TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierID).partyRole(PartyRole.Carrier.toString()).build();
      TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
      EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .transactionPartyList(Arrays.asList(carrier, booker))
          .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder().geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
          .build();
    Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
    Assert.assertTrue(rrSeries.isPresent());
    String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
    Assert.assertNotNull(rapidReservationNumber);
    Assert.assertEquals(rapidReservationNumber, "PR20000300SU1");
  }

  @Test
  public void testGetRapidReservationNumber_WithExhaustedSeries() {
    String bookerID = "802441";
    Geography geography = Geography.builder().countryCode("ABC").build();
      TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierID).partyRole(PartyRole.Carrier.toString()).build();
      TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
      EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .transactionPartyList(Arrays.asList(carrier, booker))
          .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder().geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
          .build();
    Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
    Assert.assertTrue(rrSeries.isPresent());
    String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
    Assert.assertNotNull(rapidReservationNumber);
    Assert.assertEquals(rapidReservationNumber, "PR211SU");
  }

    @Test
    public void testGetRapidReservationNumber_WITHBookersLocationCondition() {
        String bookerID = "802441";
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String rrName = TestSupport.genRandomString("TEST_NAME_");
        Condition condition = Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
            .operator(Operator.IN).valueType(ValueType.COUNTRY_CODE)
            .values(Arrays.asList("US").stream().collect(Collectors.toSet())).build();

        RapidReservation rrConfig = RapidReservation.builder().inttraCompanyId(carrierId)
            .name(rrName).suffix("SU")
            .prefix("BL").conditionList(Arrays.asList(condition))
            .range1(Range.builder().startingValue(1L).endingValue(100L).replenishAt(90L).build())
            .range2(Range.builder().startingValue(101L).endingValue(200L).replenishAt(150L).build())
            .build();

        NetworkParticipant bookerNetworkParticipant = NetworkParticipant.builder().inttraCompanyId(bookerID)
            .address(Arrays.asList(Address.builder()
                .geoLocationId("999")
                .build())).build();

        Geography geography = Geography.builder().countryId(10).countryCode("US").build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
            .transactionPartyList(Arrays.asList(carrier, booker))
            .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder()
                .geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
            .build();
        Country country = Country.builder().identifiers(Arrays.asList(CountryIdentifier.builder()
            .type(CountryIdentifierType.ISOAlpha2).value("US").build())).build();

        when(geographyService.getCountryById(Mockito.anyInt())).thenReturn(Optional.of(country));
        when(rapidReservationDao.findByInttraCompanyId(carrierId)).thenReturn(Arrays.asList(rrConfig));
        when(rapidReservationDao.findByInttraCompanyId_Name(carrierId, rrName)).thenReturn(Optional.of(rrConfig));
        when(geographyService.getGeographyById(Mockito.anyInt())).thenReturn(Optional.of(geography));
        when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.of(bookerNetworkParticipant));
        when(subscriptionConditionEvaluator.getGeographyFromNetworkParticipant(bookerNetworkParticipant)).thenReturn(geography);

        Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
        Assert.assertTrue(rrSeries.isPresent());
        String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
        Assert.assertNotNull(rapidReservationNumber);
        Assert.assertEquals(rapidReservationNumber, "BL1SU");
    }

    @Test
    public void testGetRapidReservationNumber_WithPadding() {
        String bookerID = "80244144";
        Geography geography = Geography.builder().countryCode("US").build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierID).partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
            .transactionPartyList(Arrays.asList(carrier, booker))
            .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder().geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
            .build();
        Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
        Assert.assertTrue(rrSeries.isPresent());
        String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
        Assert.assertNotNull(rapidReservationNumber);
        Assert.assertEquals(rapidReservationNumber, "PR20000300SU1");
    }

    @Test
    public void testGetRapidReservationNumberRetry() {
        String bookerID = "80244144";
        Geography geography = Geography.builder().countryCode("US").build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierID).partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .transactionPartyList(Arrays.asList(carrier, booker))
                .transactionLocationInfoList(Arrays.asList(LocationAdditionalInfo.builder().geography(geography).locationType(LocationType.PlaceOfReceipt).build()))
                .build();
        when(rapidReservationDao.updateRapidReservation(any(RapidReservation.class))).thenThrow(new ConditionalCheckFailedException("Test Error"));
        Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
        Assert.assertTrue(rrSeries.isPresent());
        String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
        Assert.assertTrue(Strings.isNullOrEmpty(rapidReservationNumber));
        verify(rapidReservationDao, times(1)).findByInttraCompanyId(anyString());
        verify(rapidReservationDao, times(5)).findByInttraCompanyId_Name(anyString(), anyString());
        verify(rapidReservationDao, times(5)).updateRapidReservation(any());
        verifyNoMoreInteractions(rapidReservationDao);

    }

    @Test
    public void testRapidReservationAlertToTxTracking() {
        Range range1 = Range.builder().startingValue(100L).endingValue(199L).replenishAt(188L).build();
        Range range2 = null;
        
        RapidReservation rapidReservation = RapidReservation.builder()
                .range1(range1)
                .range2(range2)
                .name("name")
                .inttraCompanyId("carrierId")
                .prefix("PR")
                .suffix("SU")
                .lastUsedValue(187L)
                .build();

        when(rapidReservationDao.save(any(RapidReservation.class), eq(DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES))).thenAnswer(new Answer<RapidReservation>() {
            @Override
            public RapidReservation answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });

        when(rapidReservationDao.findByInttraCompanyId_Name(any(), any())).thenReturn(Optional.of(rapidReservation));

        when(rapidReservationDao.findByInttraCompanyId(any())).thenReturn(CollectionSupport.list(rapidReservation));
       
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("carrierId").partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("bookerId").partyRole(PartyRole.Booker.toString()).build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .transactionPartyList(Arrays.asList(carrier, booker)).build();

        Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
        assertThat(rrSeries.isPresent());
        
        String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
        assertThat(rapidReservationNumber).isNotNull();
        assertThat(rapidReservationNumber).isEqualTo("PR188SU");
        verify(eventLogger, times(1)).logCloseRunEvent(any(), any(), eq(true), any());

    }
    
    @Test
    public void testRapidReservation_bookerLocation_condition_with_invalidGeolocation(){
        
        // Condition 
        Condition condition = Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
                .operator(Operator.IN).valueType(ValueType.COUNTRY_CODE)
                .values(new HashSet<>(Collections.singletonList("US"))).build();

        // Booker & Carrier
        String bookerID = TestSupport.genRandomString("BOOKER_");        
        String carrierId = TestSupport.genRandomString("CARRIER_");

        // Booker & Carrier TransactionParty         
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(PartyRole.Carrier.toString()).build();


        // RapidReservation
        RapidReservation rr = RapidReservation.builder().inttraCompanyId(carrierId)
                .name("BOOKER_LOCATION_TEST_RR").suffix("SUFFIX")
                .prefix("BKLOCCNTRYCD").conditionList(Collections.singletonList(condition))
                .range1(Range.builder().startingValue(1L).endingValue(100L).replenishAt(90L).build())
                .range2(Range.builder().startingValue(101L).endingValue(200L).replenishAt(150L).build())
                .build();

        // Geography
        Geography geography = Geography.builder().countryId(10).countryCode("US").build();

        // Country
        Country country = Country.builder().identifiers(Collections.singletonList(CountryIdentifier.builder()
                .type(CountryIdentifierType.ISOAlpha2).value("US").build())).build();

        // NetworkParticipant
        NetworkParticipant np = NetworkParticipant.builder().inttraCompanyId(bookerID)
                .address(Collections.singletonList(Address.builder()
                        .geoLocationId(null) // Invalid or null geolocation
                        .country("US")
                        .build())).build();
        
        // EnrichedAttributes
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .transactionPartyList(Arrays.asList(booker, carrier))                
                .transactionLocationInfoList(Collections.singletonList(LocationAdditionalInfo.builder()
                        .geography(geography)
                        .country(country).build()))
                .build();
                
        
        // stubbing 
        when(subscriptionConditionEvaluator.getGeographyFromNetworkParticipant(np)).thenReturn(null); // NP has null geoLocationId
        when(subscriptionConditionEvaluator.getCountryFromNetworkParticipant(np)).thenReturn(country);
        when(subscriptionConditionEvaluator.getCountryCodeFromCountry(country)).thenReturn("US");
        when(rapidReservationDao.findByInttraCompanyId(carrierId)).thenReturn(Collections.singletonList(rr));
        when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.of(np));
        when(rapidReservationDao.findByInttraCompanyId_Name(carrierId, "BOOKER_LOCATION_TEST_RR")).thenReturn(Optional.of(rr));

        Optional<RapidReservation> rrSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
        assertThat(rrSeries.isPresent()).isTrue();
        String rapidReservationNumber = rapidReservationService.getRapidReservationNumber(rrSeries.get());
        assertThat(rapidReservationNumber).isNotNull();
        assertThat(rapidReservationNumber).isEqualTo("BKLOCCNTRYCD1SUFFIX");
    }
}

package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.validation.CargoValidations;
import com.inttra.mercury.booking.model.request.validation.EquipmentValidations;
import com.inttra.mercury.booking.model.request.validation.LocationValidations;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.CarrierValidations;
import com.inttra.mercury.booking.validation.HeaderLocationValidations;
import com.inttra.mercury.booking.validation.OptionalValidations;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ReferenceValidations;
import com.inttra.mercury.booking.validation.RequestLegValidations;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Clock;
import java.util.List;

public class ValidationServiceTest {


	@Test
	public void testCalcCarrierRules() {

		Integer carrierId = 888999;
		Integer bookerId = 999999;
		String placeOfReceiptLocationCode = "USLBC";
		String placeOfDeliveryLocationCode = "CNSHA";
		Channel channel = Channel.WEB;
		List<Condition> conditions = CollectionSupport.list(
				new Condition(TargetType.BOOKER, Operator.IN, ValueType.INTTRA_COMPANY_ID, CollectionSupport.list(bookerId.toString())),
				new Condition(TargetType.CHANNEL, Operator.IN, ValueType.CHANNEL, CollectionSupport.list(Channel.WEB.name())));

		OptionalValidation carrierRule = new OptionalValidation(carrierId, ModuleType.Booking, "cargoWeightRequired",
				conditions, ConditionOperator.AND, null, null);

		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(bookerId);

		PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
		Mockito.when(partyLocator.resolveParty(Mockito.any(Party.class), Mockito.anyString()))
				.thenAnswer((Answer<TransactionParty>) invocation -> invocation.getArgument(0));

		OptionalValidationsService optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
		Mockito.when(optionalValidationsService.getOptionalValidations(Mockito.eq(String.valueOf(carrierId))))
				.thenReturn(CollectionSupport.list(carrierRule));

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
		LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
		BookingAuthorizer bookingAuthorizer = Mockito.mock(BookingAuthorizer.class);
		PartyValidations partyValidations = new PartyValidations();
		ValidationHelper validationHelper = new ValidationHelper();
		ValidationPlanFactory validationPlanFactory = ValidationPlanFactory.builder()
				.optionalValidations(new OptionalValidations(referenceDataService, Clock.systemUTC()))
				.partyValidations(partyValidations)
				.headerLocationValidations(new HeaderLocationValidations())
				.requestLegValidations(new RequestLegValidations())
				.requestAmendReferenceValidations(new ReferenceValidations())
				.requestAmendLocationValidations(new LocationValidations(validationHelper))
				.bookerValidations(new BookerValidations(bookingLocator))
				.requestAmendEquipmentValidations(new EquipmentValidations(referenceDataService, validationHelper))
				.requestAmendCargoValidations(new CargoValidations(validationHelper, referenceDataService))
				.optionalValidationsService(optionalValidationsService)
				.carrierValidations(new CarrierValidations(optionalValidationsService))
				.build();

		ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, bookingAuthorizer, validationPlanFactory, partyValidations, referenceDataService, networkParticipantService);
		
		List<String> carrierRules = validationService.calcCarrierRules(actor, String.valueOf(carrierId), String.valueOf(bookerId), placeOfReceiptLocationCode, placeOfDeliveryLocationCode, channel);

		Assert.assertNotNull(carrierRules);
		Assert.assertEquals(carrierRules.size(), 1);
		Assert.assertEquals(carrierRules.get(0), "cargoWeightRequired");

	}
}

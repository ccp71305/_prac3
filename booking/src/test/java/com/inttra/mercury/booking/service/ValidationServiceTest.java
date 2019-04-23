package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.persistence.CarrierRuleDao;
import com.inttra.mercury.booking.carrierrule.service.ConfigurationService;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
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
import com.inttra.mercury.booking.validation.ValidationRule;
import com.inttra.mercury.util.CollectionSupport;

import java.time.Clock;
import java.util.List;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationServiceTest {


	@Test
	public void testCalcCarrierRules() {

		Integer carrierId = 888999;
		Integer bookerId = 999999;
		String placeOfReceiptLocationCode = "USLBC";
		String placeOfDeliveryLocationCode = "CNSHA";
		Channel channel = Channel.WEB;

		CarrierRule carrierRule = new CarrierRule(String.valueOf(carrierId), "cargoWeightRequired", 
				CollectionSupport.list(
						new Condition(ConditionTarget.BOOKER_COMPANY_ID, String.valueOf(bookerId)),
						new Condition(ConditionTarget.CHANNEL, String.valueOf(Channel.WEB))),
				null);

		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(bookerId);

		PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
		Mockito.when(partyLocator.resolveParty(Mockito.any(Party.class), Mockito.anyString())).thenAnswer(new Answer<TransactionParty>() {
			@Override
			public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
				return invocation.getArgument(0);
			}
		});

		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		Mockito.when(carrierRuleDao.findByCarrierId(Mockito.eq(String.valueOf(carrierId)))).thenReturn(CollectionSupport.list(carrierRule));

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		ConfigurationService configurationService = new ConfigurationService(networkParticipantService, geographyService, carrierRuleDao);
		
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
				.carrierValidations(new CarrierValidations(configurationService))
				.carrierRuleDao(carrierRuleDao)
				.build();

		ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, bookingAuthorizer, validationPlanFactory, partyValidations, referenceDataService);
		
		List<String> carrierRules = validationService.calcCarrierRules(actor, String.valueOf(carrierId), String.valueOf(bookerId), placeOfReceiptLocationCode, placeOfDeliveryLocationCode, channel);

		Assert.assertNotNull(carrierRules);
		Assert.assertEquals(carrierRules.size(), 1);
		Assert.assertEquals(carrierRules.get(0), "cargoWeightRequired");

	}
}

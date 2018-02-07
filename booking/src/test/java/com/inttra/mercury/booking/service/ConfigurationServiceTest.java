package com.inttra.mercury.booking.service;

import java.util.Collections;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.dao.CarrierRuleDao;
import com.inttra.mercury.booking.model.CarrierRule;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;

public class ConfigurationServiceTest {

	@Test
	public void testCreateCarrierRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		Mockito.when(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"))).thenReturn(new NetworkParticipant(0, "", "888999", null));
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		CarrierRule configured = configurationService.createCarrierRule(actor, "888999", "Test", Collections.emptyList());
		
		Assert.assertNotNull(configured);
		Assert.assertEquals(configured.getCarrierId(), "888999");
		Assert.assertEquals(configured.getRuleName(), "Test");
		
		Mockito.verify(networkParticipantServiceClient).getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"));
		Mockito.verify(validationPlanFactory).getOptionalValidationRuleNames();
		Mockito.verify(carrierRuleDao).findByCarrierId(Mockito.eq("888999"));
		Mockito.verify(carrierRuleDao).save(Mockito.eq(configured));
		
		Mockito.verifyNoMoreInteractions(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);
		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testCreateCarrierRuleNonexistentCarrier() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);

		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);

		configurationService.createCarrierRule(actor, "888999", "Test", Collections.emptyList());
		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testCreateCarrierRuleInvalidRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		Mockito.when(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"))).thenReturn(new NetworkParticipant(0, "", "888999", null));

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);

		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);

		configurationService.createCarrierRule(actor, "888999", "Foo", Collections.emptyList());

	}
	
	@Test
	public void testDeleteCarrierRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String ruleId = TestSupport.genRandomString("RULE_");
		
		CarrierRule configured = Mockito.mock(CarrierRule.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		Mockito.when(carrierRuleDao.findByCarrierIdAndRuleId(carrierId, ruleId)).thenReturn(configured);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);

		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.deleteCarrierRule(actor, carrierId, ruleId);
		
		Mockito.verify(carrierRuleDao).findByCarrierIdAndRuleId(Mockito.eq(carrierId), Mockito.eq(ruleId));
		Mockito.verify(carrierRuleDao).delete(Mockito.eq(configured));
		
		Mockito.verifyNoMoreInteractions(carrierRuleDao);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testDeleteCarrierRuleNonexistent() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String ruleId = TestSupport.genRandomString("RULE_");
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.deleteCarrierRule(actor, carrierId, ruleId);

		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Duplicate of rule.*")
	public void testCreateCarrierRuleDuplicate() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		Mockito.when(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"))).thenReturn(new NetworkParticipant(0, "", "888999", null));
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		Mockito.when(carrierRuleDao.findByCarrierId(Mockito.eq("888999"))).thenReturn(CollectionSupport.list(new CarrierRule("888999", "Test", Collections.emptyList())));
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.createCarrierRule(actor, "888999", "Test", Collections.emptyList());

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such booker.*")
	public void testValidateConditionNonexistentBooker() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.validateCondition(new Condition(ConditionTarget.BOOKER_COMPANY_ID, "000000"));

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such country.*")
	public void testValidateConditionNonexistentCountry() {

		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.validateCondition(new Condition(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID, "000000"));

	}

	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such location.*")
	public void testValidateConditionNonexistentLocation() {

		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, geographyService, carrierRuleDao, validationPlanFactory);
		
		configurationService.validateCondition(new Condition(ConditionTarget.PLACE_OF_RECEIPT_LOCATION_ID, "000000"));

	}
}

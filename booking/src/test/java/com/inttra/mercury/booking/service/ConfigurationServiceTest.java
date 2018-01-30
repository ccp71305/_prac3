package com.inttra.mercury.booking.service;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.dao.CarrierRuleDao;
import com.inttra.mercury.booking.model.CarrierRule;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;

public class ConfigurationServiceTest {

	@Test
	public void testCreateCarrierRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		Mockito.when(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"))).thenReturn(new NetworkParticipant(0, "", "888999", null));
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);
		
		CarrierRule configured = configurationService.createCarrierRule(actor, "888999", "Test");
		
		Assert.assertNotNull(configured);
		Assert.assertEquals(configured.getCarrierId(), "888999");
		Assert.assertEquals(configured.getRuleName(), "Test");
		
		Mockito.verify(networkParticipantServiceClient).getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"));
		Mockito.verify(validationPlanFactory).getOptionalValidationRuleNames();
		Mockito.verify(carrierRuleDao).save(Mockito.eq(configured));
		
		Mockito.verifyNoMoreInteractions(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);
		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testCreateCarrierRuleNonexistentCarrier() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);

		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);

		configurationService.createCarrierRule(actor, "888999", "Test");
		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testCreateCarrierRuleInvalidRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
		Mockito.when(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(Mockito.eq("888999"))).thenReturn(new NetworkParticipant(0, "", "888999", null));

		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);

		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		Mockito.when(validationPlanFactory.getOptionalValidationRuleNames()).thenReturn(CollectionSupport.set("Test"));
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);

		configurationService.createCarrierRule(actor, "888999", "Foo");

	}
	
	@Test
	public void testDeleteCarrierRule() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String ruleId = TestSupport.genRandomString("RULE_");
		
		CarrierRule configured = Mockito.mock(CarrierRule.class);
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		Mockito.when(carrierRuleDao.findByCarrierIdAndRuleId(carrierId, ruleId)).thenReturn(configured);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);

		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);
		
		configurationService.deleteCarrierRule(actor, carrierId, ruleId);
		
		Mockito.verify(carrierRuleDao).findByCarrierIdAndRuleId(Mockito.eq(carrierId), Mockito.eq(ruleId));
		Mockito.verify(carrierRuleDao).delete(Mockito.eq(configured));
		
		Mockito.verifyNoMoreInteractions(carrierRuleDao);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testDeleteCarrierRuleNonexistent() {
		
		NetworkParticipantServiceClient networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String ruleId = TestSupport.genRandomString("RULE_");
		
		CarrierRuleDao carrierRuleDao = Mockito.mock(CarrierRuleDao.class);
		
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		ConfigurationService configurationService = new ConfigurationService(networkParticipantServiceClient, carrierRuleDao, validationPlanFactory);
		
		configurationService.deleteCarrierRule(actor, carrierId, ruleId);

		
	}

}

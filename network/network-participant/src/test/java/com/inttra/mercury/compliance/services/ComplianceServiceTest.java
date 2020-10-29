package com.inttra.mercury.compliance.services;

import Utils.ResourceHelper;
import com.inttra.mercury.compliance.model.ComplianceListScreenRequest;
import com.inttra.mercury.compliance.model.ComplianceListScreenResponse;
import com.inttra.mercury.registration.service.RegistrationService;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.xml.bind.JAXBException;
import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ComplianceServiceTest {

  private ComplianceService complianceService;
  private RegistrationService registrationService;
  private RestrictedPartyScreeningService rpsService;

  @Before
  public void setUp() throws Exception {

    registrationService = mock(RegistrationService.class);
    rpsService = mock(RestrictedPartyScreeningService.class);
    complianceService = new ComplianceService(rpsService, registrationService);

  }

  @Test
  public void doCompliance() throws IOException, JAXBException {

    ComplianceListScreenRequest request = ResourceHelper.getXmlResourceAUnmarshaller("compliance/compliancerequest.xml", ComplianceListScreenRequest.class);
    IntegrationMessageControl integrationMessageControl =  IntegrationMessageControl.builder()
            .action(Action.PARTIAL_UPDATE)
            .businessKey(BusinessKey.builder().partnerId("999999999").build())
            .build();

    when(registrationService.getInttraCompanyId(anyString())).thenReturn(999999999L);
    PartnerOutboundResponse pResponse = PartnerOutboundResponse.builder()
            .integrationMessageControl(integrationMessageControl)
            .partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build()).build();
    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(pResponse);

    ComplianceListScreenResponse response = complianceService.doCompliance(request);

    Assert.assertNotNull(response);
    Assert.assertNotNull(response.getResponseHeader());
    Assert.assertNotNull(response.getResults());
    Assert.assertEquals(request.getRequestHeader().getRequestXlogID(), response.getResponseHeader().getRequestXlogID());
    Assert.assertEquals(true, response.getResults().isFailureReported());

    verify(registrationService, times(1)).getInttraCompanyId(anyString());
    verify(registrationService, times(1)).updateOfacStatus(anyString(),any(Long.class), anyString());
    verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyNoMoreInteractions(registrationService, rpsService);
  }
}

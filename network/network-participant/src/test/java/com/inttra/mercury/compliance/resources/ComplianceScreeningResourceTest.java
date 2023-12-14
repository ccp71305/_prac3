package com.inttra.mercury.compliance.resources;

import com.inttra.mercury.compliance.model.Request.Address;
import com.inttra.mercury.compliance.model.Request.Contacts;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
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

import jakarta.ws.rs.BadRequestException;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ComplianceScreeningResourceTest {

  private RestrictedPartyScreeningService rpsService;
  private ComplianceScreeningService complianceScreeningService;

  @Before
  public void setUp() throws Exception {
    rpsService = mock(RestrictedPartyScreeningService.class);
    complianceScreeningService = new ComplianceScreeningService(rpsService);
  }

  @Test
  public void doCompliance() {

    NPComplianceRequest npComplianceRequest = NPComplianceRequest.builder()
            .address(Address.builder()
                    .addressLine1("AddressLine1")
                    .addressLine2("AddressLine2")
                    .addressLine3("AddressLine3")
                    .cityName("Bengaluru")
                    .countryCode("IN")
                    .postalCode("560027")
                    .build())
            .companyName("Test Company Name")
            .inttraCompanyId("999999999")
            .contacts(Contacts.builder()
                    .name("TestContactName")
                    .emailAddresses(Collections.singletonList("test@inttra.com"))
                    .mobileNumbers(Collections.singletonList("99999999999"))
                    .faxNumbers(Collections.singletonList("99999999998"))
                    .phoneNumbers(Collections.singletonList("99999999997"))
                    .build())
            .build();

    IntegrationMessageControl integrationMessageControl =  IntegrationMessageControl.builder()
            .action(Action.PARTIAL_UPDATE)
            .businessKey(BusinessKey.builder().partnerId("999999999").build())
            .build();

    PartnerOutboundResponse pResponse = PartnerOutboundResponse.builder()
            .integrationMessageControl(integrationMessageControl)
            .partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build()).build();

    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(pResponse);

    NPComplianceResponse npComplianceResponse = complianceScreeningService.doCompliance(npComplianceRequest);
    Assert.assertNotNull(npComplianceResponse);
    Assert.assertEquals(npComplianceResponse.getInttraCompanyId(), npComplianceRequest.getInttraCompanyId());
    Assert.assertEquals(RpsStatus.HOLD, npComplianceResponse.getRpsStatus());

    verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyNoMoreInteractions(rpsService);
  }


  @Test
  public void doCompliance_RPSException() {

    NPComplianceRequest npComplianceRequest = NPComplianceRequest.builder()
            .address(Address.builder()
                    .addressLine1("AddressLine1")
                    .addressLine2("AddressLine2")
                    .addressLine3("AddressLine3")
                    .cityName("Bengaluru")
                    .countryCode("IN")
                    .postalCode("560027")
                    .build())
            .companyName("Test Company Name")
            .inttraCompanyId("999999999")
            .contacts(Contacts.builder()
                    .name("TestContactName")
                    .emailAddresses(Collections.singletonList("test@inttra.com"))
                    .mobileNumbers(Collections.singletonList("99999999999"))
                    .build())
            .build();

    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenThrow(new RuntimeException("Service Exception"));

    NPComplianceResponse npComplianceResponse = complianceScreeningService.doCompliance(npComplianceRequest);
    Assert.assertNotNull(npComplianceResponse);
    Assert.assertEquals(npComplianceResponse.getInttraCompanyId(), npComplianceRequest.getInttraCompanyId());
    Assert.assertNull(npComplianceResponse.getRpsStatus());
    Assert.assertEquals("Service Exception", npComplianceResponse.getError());

    verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyNoMoreInteractions(rpsService);
  }

  @Test
  public void doComplianceBadRequest() {
    testForBadRequestException(NPComplianceRequest.builder().build());
    testForBadRequestException(NPComplianceRequest.builder().inttraCompanyId("999").companyName("").build());
    testForBadRequestException(NPComplianceRequest.builder().companyName("999").build());
    testForBadRequestException(NPComplianceRequest.builder().inttraCompanyId("").companyName("").build());
  }


  private void testForBadRequestException(NPComplianceRequest npComplianceRequest) {
    try {
      complianceScreeningService.doCompliance(npComplianceRequest);
      Assert.fail();
    }
    catch (BadRequestException bde) {
    }

  }

}

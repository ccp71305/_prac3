package com.inttra.mercury.user.service.rps;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class UserComplianceServiceTest {

  private RestrictedPartyScreeningService rpsService;
  private UserComplianceService userComplianceService;

  private PartnerOutboundResponse rpsResponsePass;
  private PartnerOutboundResponse rpsResponseHold;


  @Before
  public void setUp() throws Exception {

    this.rpsService = mock(RestrictedPartyScreeningService.class);
    this.userComplianceService = new UserComplianceService(rpsService);

    IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
            .action(Action.FULL_UPDATE)
            .businessKey(BusinessKey.builder().partnerId("1000").build())
            .build();

    rpsResponsePass = PartnerOutboundResponse.builder().integrationMessageControl(integrationMessageControl).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build()).build();
    rpsResponseHold = PartnerOutboundResponse.builder().integrationMessageControl(integrationMessageControl).partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build()).build();
  }

  @Test
  public void doCompliance_Pass() {
    User user = ResourceHelper.getJsonResource("user.json", User.class);
    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponsePass);
    boolean complianceResult = userComplianceService.doCompliance(user);
    Assert.assertTrue(complianceResult);
    verify(rpsService ,times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyZeroInteractions(rpsService);
  }

  @Test
  public void doCompliance_HOLD() {
    User user = ResourceHelper.getJsonResource("user.json", User.class);
    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponseHold);
    boolean complianceResult = userComplianceService.doCompliance(user);
    Assert.assertFalse(complianceResult);
    verify(rpsService ,times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyZeroInteractions(rpsService);
  }

  @Test
  public void doCompliance_Ex() {
    User user = ResourceHelper.getJsonResource("user.json", User.class);
    when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenThrow(new RuntimeException("Test exception"));
    boolean complianceResult = userComplianceService.doCompliance(user);
    Assert.assertFalse(complianceResult);
    verify(rpsService ,times(1)).screenParty(any(PartnerInboundRequest.class));
    verifyZeroInteractions(rpsService);
  }
}

package com.inttra.mercury.networkparticipant.service;

import Utils.ResourceHelper;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class CompanyServiceTest {

  private InttraCompanyDao inttraCompanyDao;
  private CompanyCreationConfig companyCreationConfig;
  private NetworkParticipantService networkParticipantService;
  private CompanyService companyService;
  private SecurityContext securityContext;

  @Before
  public void setUp() throws Exception {
    this.inttraCompanyDao = mock(InttraCompanyDao.class);
    this.companyCreationConfig = new CompanyCreationConfig();
    this.companyCreationConfig.setApproverUserId("1001");
    this.networkParticipantService = mock(NetworkParticipantService.class);
    this.companyService = new CompanyService(companyCreationConfig, inttraCompanyDao, networkParticipantService);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

  }

  @Test
  public void createInttraCompany() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getResourceAsObject("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

    when(inttraCompanyDao.approveCompany(any(ESApproveProcess.class))).thenReturn(ESApproveProcess.builder().responseMessage("APPROVED").build());
    companyService.createInttraCompany(inttraPrincipal, ccRequest1);

    verify(inttraCompanyDao, times(1)).insertESRequestForAccess(any(ESRequestForAccess.class));
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESRequestForAccess();
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessAddress(any(ESRequestForAccessAddress.class));
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessContactInfo(any(ESRequestForAccessContact.class));
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESReqAccessContactInfo();
    verify(inttraCompanyDao, times(1)).approveCompany(any(ESApproveProcess.class));
    verify(inttraCompanyDao, times(1)).getLanguageId(anyString());
    verifyZeroInteractions(networkParticipantService);
    verifyNoMoreInteractions(inttraCompanyDao, networkParticipantService);
  }

  @Test(expected = RuntimeException.class)
  public void createInttraCompany_Exception() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getResourceAsObject("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(inttraCompanyDao.approveCompany(any(ESApproveProcess.class))).thenReturn(ESApproveProcess.builder().responseMessage("FAILED").build());
    companyService.createInttraCompany(inttraPrincipal, ccRequest1);

  }

  @Test
  public void createNetworkParticipant() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getResourceAsObject("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantService.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1001).build());
    companyService.createNetworkParticipant(inttraPrincipal, ccRequest1);
    verify(networkParticipantService, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(networkParticipantService, times(3)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantService, times(1)).getLanguageName(anyString());
    verifyNoMoreInteractions(networkParticipantService);
    verifyZeroInteractions(inttraCompanyDao);
  }

  @Test
  public void getNextInttraCompanyId() {
    long nextInttraCompanyId = new Random().nextLong();
    when(inttraCompanyDao.getNextInttraCompanyId()).thenReturn(nextInttraCompanyId);
    Assert.assertEquals(nextInttraCompanyId, companyService.getNextInttraCompanyId());
    verify(inttraCompanyDao, times(1)).getNextInttraCompanyId();
    verifyNoMoreInteractions(inttraCompanyDao);
  }
}

package com.inttra.mercury.networkparticipant.service.provider.inttra;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.SecurityContext;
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
import static org.mockito.Mockito.when;

public class InttraCompanyServiceTest {

  private InttraCompanyDao inttraCompanyDao;
  private CompanyCreationConfig companyCreationConfig;
  private SecurityContext securityContext;
  private InttraCompanyService inttraCompanyService;

  @Before
  public void setUp() throws Exception {
    this.inttraCompanyDao = mock(InttraCompanyDao.class);
    this.companyCreationConfig = new CompanyCreationConfig();
    this.companyCreationConfig.setApproverUserId("1001");
    this.inttraCompanyService = new InttraCompanyService(companyCreationConfig, inttraCompanyDao);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());
  }

  @Test
  public void createInttraCompany() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

    when(inttraCompanyDao.approveCompany(any(ESApproveProcess.class))).thenReturn(ESApproveProcess.builder().responseMessage("APPROVED").build());
    inttraCompanyService.createInttraCompany(inttraPrincipal, ccRequest1);

    verify(inttraCompanyDao, times(1)).insertESRequestForAccess(any(ESRequestForAccess.class));
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESRequestForAccess();
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessAddress(any(ESRequestForAccessAddress.class));
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessContactInfo(any(ESRequestForAccessContact.class));
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESReqAccessContactInfo();
    verify(inttraCompanyDao, times(1)).approveCompany(any(ESApproveProcess.class));
    verify(inttraCompanyDao, times(1)).getLanguageId(anyString());
    verifyNoMoreInteractions(inttraCompanyDao);
  }

  @Test(expected = RuntimeException.class)
  public void createInttraCompany_Exception() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(inttraCompanyDao.approveCompany(any(ESApproveProcess.class))).thenReturn(ESApproveProcess.builder().responseMessage("FAILED").build());
    inttraCompanyService.createInttraCompany(inttraPrincipal, ccRequest1);

  }

  @Test
  public void getNextInttraCompanyId() {
    long nextInttraCompanyId = new Random().nextLong();
    when(inttraCompanyDao.getNextInttraCompanyId()).thenReturn(nextInttraCompanyId);
    Assert.assertEquals(nextInttraCompanyId, inttraCompanyService.getNextInttraCompanyId());
    verify(inttraCompanyDao, times(1)).getNextInttraCompanyId();
    verifyNoMoreInteractions(inttraCompanyDao);
  }

  @Test
  public void activateCompany() {
    User user = (User) securityContext.getUserPrincipal();
    inttraCompanyService.updateCompanyStatus(8888888, user, "Active");
    verify(inttraCompanyDao, times(1)).activateCompany(8888888,user.getLegacyUserId());
  }

  @Test
  public void deactivateCompany() {
    User user = (User) securityContext.getUserPrincipal();
    inttraCompanyService.updateCompanyStatus(8888888, user, "Inactive");
    verify(inttraCompanyDao, times(1)).deactivateCompany(8888888,user.getLegacyUserId());
  }
}

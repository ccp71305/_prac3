package com.inttra.mercury.networkparticipant.service.provider.mercury;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class MercuryCompanyServiceTest {

  private SecurityContext securityContext;
  private NetworkParticipantDao networkParticipantDao;
  private EntitlementsDao entitlementsDao;
  private MercuryCompanyService mercuryCompanyService;

  @Before
  public void setUp() throws Exception {
    this.networkParticipantDao = mock(NetworkParticipantDao.class);
    this.entitlementsDao = mock(EntitlementsDao.class);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

    this.mercuryCompanyService = new MercuryCompanyService(networkParticipantDao, entitlementsDao);
  }

  @Test
  public void createNetworkParticipant() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1001).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest1);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
    verifyNoMoreInteractions(networkParticipantDao, entitlementsDao);
  }

  @Test
  public void createNetworkParticipantNORole() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1001).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest1);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
    verifyNoMoreInteractions(networkParticipantDao, entitlementsDao);
  }

  @Test
  public void updateCompanyStatus() throws IOException {
    User user = (User) securityContext.getUserPrincipal();
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
    mercuryCompanyService.updateCompanyStatus(1001,user,"Active");
    verify(networkParticipantDao, times(1)).upsertNetworkParticipant(networkParticipant);
  }

  @Test(expected = WebApplicationException.class)
  public void updateCompanyStatusWithException() throws IOException {
    User user = (User) securityContext.getUserPrincipal();
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
    mercuryCompanyService.updateCompanyStatus(12345, user, "Active");
    verify(networkParticipantDao, times(1)).upsertNetworkParticipant(networkParticipant);
  }

  @Test
  public void testCompanyNameSplit() {
    NetworkParticipant networkParticipant = null;

    // Set name to name1
    networkParticipant = NetworkParticipant.builder().name("Test Company").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test Company", networkParticipant.getName());
    Assert.assertEquals("Test Company", networkParticipant.getName1());
    Assert.assertTrue(Strings.isNullOrEmpty(networkParticipant.getName2()));

    networkParticipant = NetworkParticipant.builder().name("Test Company Test Company Test Company Test Company").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test Company Test Company Test Company Test Company", networkParticipant.getName());
    Assert.assertEquals("Test Company Test Company Test", networkParticipant.getName1());
    Assert.assertEquals("Company Test Company", networkParticipant.getName2());

    networkParticipant = NetworkParticipant.builder().name("TestCompanyTestCompanyTestCompanyTestCompany").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("TestCompanyTestCompanyTestCompanyTestCompany", networkParticipant.getName());
    Assert.assertEquals("TestCompanyTestCompanyTestCompanyTe", networkParticipant.getName1());
    Assert.assertEquals("stCompany", networkParticipant.getName2());

    networkParticipant = NetworkParticipant.builder().name("Test CompanyTestCompanyTestCompanyTestCompany").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test CompanyTestCompanyTestCompanyTestCompany", networkParticipant.getName());
    Assert.assertEquals("Test", networkParticipant.getName1());
    Assert.assertEquals("CompanyTestCompanyTestCompanyTestCo", networkParticipant.getName2());
  }
}

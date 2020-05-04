package com.inttra.mercury.registration.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.inttra.model.ESAddress;
import com.inttra.mercury.registration.persistence.inttra.model.ESCompany;
import com.inttra.mercury.registration.persistence.inttra.model.ESContact;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class MercuryCompanyAdaptorTest {

  private InttraCompanyDao inttraCompanyDao;
  private NetworkParticipantService networkParticipantService;
  private MercuryCompanyAdaptor mercuryCompanyAdaptor;
  private InttraPrincipal loggedInUser;

  @Before
  public void setUp() throws Exception {
    this.inttraCompanyDao = mock(InttraCompanyDao.class);
    this.networkParticipantService = mock(NetworkParticipantService.class);
    this.mercuryCompanyAdaptor = new MercuryCompanyAdaptor(inttraCompanyDao, networkParticipantService);
    this.loggedInUser = mock(InttraPrincipal.class);
  }

  @Test(expected = IllegalArgumentException.class)
  public void createAccountNoCompanyFound() {
      String inttraCompanyId = "12345";
      mercuryCompanyAdaptor.createAccount(loggedInUser, inttraCompanyId);
  }

  @Test
  public void createAccount() {
    String inttraCompanyId = "12345";
    when(loggedInUser.calcFullName()).thenReturn("FullUserName");

    ESCompany esCompany = ESCompany.builder()
            .inttraCompanyId(12345L)
            .companyFunction("Shipper")
            .companyName("TestCompany")
            .legacyStatus("Active")
            .build();

    ESAddress esAddress = ESAddress.builder()
            .street1("StreetAdd")
            .city("Bangalore")
            .countryName("India")
            .postalCode("560027")
            .subDivision("Karnataka")
            .unlocCode("INBOM")
            .build();

    ESContact esContact = ESContact.builder()
            .firstName("fName")
            .surName("sName")
            .department("Dev")
            .emailAddress("fs@inttra.com")
            .primaryPhone("23456789")
            .build();

    when(inttraCompanyDao.getESCompany(any())).thenReturn(esCompany);
    when(inttraCompanyDao.getESCompanyAddress(any())).thenReturn(esAddress);
    when(inttraCompanyDao.getESCompanyContact(any())).thenReturn(esContact);
    when(networkParticipantService.addNetworkParticipant(any())).thenReturn(NetworkParticipant.builder().id(123).build());
    mercuryCompanyAdaptor.createAccount(loggedInUser, inttraCompanyId);
    verify(inttraCompanyDao, times(1)).getESCompany(any());
    verify(inttraCompanyDao, times(1)).getESCompanyAddress(any());
    verify(inttraCompanyDao, times(1)).getESCompanyContact(any());
    verify(networkParticipantService, times(1)).addNetworkParticipant(any());
    verify(networkParticipantService, times(3)).addEntitlement(any());
    verifyNoMoreInteractions(inttraCompanyDao, networkParticipantService);
  }


}

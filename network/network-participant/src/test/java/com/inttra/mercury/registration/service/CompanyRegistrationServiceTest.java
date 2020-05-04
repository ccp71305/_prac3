package com.inttra.mercury.registration.service;

import Utils.ResourceHelper;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AggregatedValidationException;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.model.RegistrationRequestType;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.model.RequestHeaderType;
import com.inttra.mercury.registration.model.RequestPayload;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Collections;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CompanyRegistrationServiceTest {

  private InttraCompanyService inttraCompanyService;
  private CompanyRegistrationService companyRegistrationService;
  private MercuryCompanyAdapter mercuryCompanyAdapter;
  private InttraPrincipal inttraPrincipal;

  @Before
  public void setUp() throws Exception {
    inttraCompanyService = mock(InttraCompanyService.class);
    mercuryCompanyAdapter = mock(MercuryCompanyAdapter.class);
    inttraPrincipal = mock(InttraPrincipal.class);
    companyRegistrationService = new CompanyRegistrationService(inttraCompanyService, mercuryCompanyAdapter);
  }

  @Test(expected = AggregatedValidationException.class)
  public void approveAmountWithException() throws IOException {
    when(inttraCompanyService.createAccount(any())).thenReturn(ReqAccessResult.builder().companyINTTRAID("123456").build());
    ReqAccessCompany reqAccessCompany = ResourceHelper.getXmlResourceAsObject("registration/requestaccesscompany.xml", ReqAccessCompany.class);
    RegistrationRequestType registrationRequestType = new RegistrationRequestType();
    registrationRequestType.setRequestPayload(RequestPayload.builder().partyGroup(Collections.singletonList(reqAccessCompany)).build());
    ApproveAccountResponse approveAccountResponse = companyRegistrationService.approveAccount(inttraPrincipal, registrationRequestType);
  }

  @Test
  public void approveAmount() throws IOException {
    when(inttraCompanyService.createAccount(any())).thenReturn(ReqAccessResult.builder().companyINTTRAID("123456").build());
    ReqAccessCompany reqAccessCompany = ResourceHelper.getXmlResourceAsObject("registration/requestaccesscompany.xml", ReqAccessCompany.class);
    RegistrationRequestType registrationRequestType = new RegistrationRequestType();
    registrationRequestType.setRequestPayload(RequestPayload.builder().partyGroup(Collections.singletonList(reqAccessCompany)).build());
    registrationRequestType.setRequestHeader(RequestHeaderType.builder().build());
    ApproveAccountResponse approveAccountResponse = companyRegistrationService.approveAccount(inttraPrincipal, registrationRequestType);
    assertNotNull(approveAccountResponse);
  }
}

package com.inttra.mercury.registration.service;

import Utils.ResourceHelper;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.inttra.InttraUserDao;
import com.inttra.mercury.registration.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Random;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class InttraCompanyServiceTest {

  private InttraCompanyDao inttraCompanyDao;

  private InttraUserDao inttraUserDao;

  private XlogService xlogService;

  private InttraCompanyService inttraCompanyService;

  private RegistrationService registrationService;

  @Before
  public void setUp() throws Exception {
    inttraCompanyDao = mock(InttraCompanyDao.class);
    inttraUserDao = mock(InttraUserDao.class);
    xlogService = mock(XlogService.class);
    registrationService = mock(RegistrationService.class);

    inttraCompanyService = new InttraCompanyService(inttraCompanyDao, inttraUserDao, xlogService, registrationService);
  }


  @Test
  public void createAccountWithNoXlogFound() throws IOException {
    ReqAccessCompany reqAccessCompany = ResourceHelper.getXmlResourceAsObject("registration/requestaccesscompany.xml", ReqAccessCompany.class);
    ReqAccessResult reqAccessResult = inttraCompanyService.createAccount(reqAccessCompany);
    assertNotNull(reqAccessResult);
    assertEquals(reqAccessCompany.getExternalReferenceId(), reqAccessResult.getExternalReferenceId());
    assertNotNull(reqAccessResult.getExceptionBlock());
    assertNotNull(reqAccessResult.getExceptionBlock().getException());
    assertEquals(1, reqAccessResult.getExceptionBlock().getException().size());
    assertTrue(reqAccessResult.getExceptionBlock().getException().get(0).getDetail().contains("No xlog details found for ExternalRefId:"));
  }

  @Test
  public void createAccount() throws IOException {
    ReqAccessCompany reqAccessCompany = ResourceHelper.getXmlResourceAsObject("registration/requestaccesscompany.xml", ReqAccessCompany.class);
    XlogDetail xlogDetail = ResourceHelper.getResourceAsObject("registration/xlogdetail.json", XlogDetail.class);
    BigDecimal externalRefId = new BigDecimal(reqAccessCompany.getExternalReferenceId());
    Long inttraCompanyId = 123456L;
    when(xlogService.getXlogDetail(eq(externalRefId))).thenReturn(xlogDetail);
    when(inttraCompanyDao.requestAccountFoundByExternalId(externalRefId.toPlainString())).thenReturn(false);
    when(inttraCompanyDao.getNextSequenceNumberForESRequestForAccess()).thenReturn(new Random().nextLong());
    when(registrationService.getInttraCompanyId(externalRefId.toPlainString())).thenReturn(inttraCompanyId);
    when(inttraCompanyDao.approveCompany(any())).thenReturn(ESApproveProcess.builder().responseMessage("APPROVED").companyId(inttraCompanyId).build());
    ReqAccessResult reqAccessResult = inttraCompanyService.createAccount(reqAccessCompany);

    assertNotNull(reqAccessResult);
    assertEquals(inttraCompanyId.toString(), reqAccessResult.getCompanyINTTRAID());

    verify(xlogService, times(1)).getXlogDetail(externalRefId);
    verify(inttraCompanyDao, times(1)).insertESRequestForAccess(any());
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessAddress(any());
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessContactInfo(any());
    verify(inttraCompanyDao, times(1)).getInttraCarrierSet();
    verify(inttraCompanyDao, times(1)).insertESRequestAccessCarriers(any());
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESRequestForAccess();
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESReqAccessContactInfo();
    verify(inttraCompanyDao, times(1)).requestAccountFoundByExternalId(externalRefId.toPlainString());
    verify(inttraCompanyDao, times(1)).approveCompany(any());
    verify(inttraUserDao, times(1)).getUserIdFromloginName(any());
    verify(inttraUserDao, times(1)).doesUserPasswordExists(any());
    verify(xlogService, times(1)).updateXLOG(any());
    verify(registrationService, times(1)).getInttraCompanyId(externalRefId.toPlainString());
    verify(registrationService, times(1)).updateCompanyCreationStatus(externalRefId.toPlainString(), 123456L, "CREATED");
    verifyNoMoreInteractions(inttraCompanyDao, inttraUserDao, xlogService);
  }

  @Test
  public void createAccountWithCompanyRejected() throws IOException {
    ReqAccessCompany reqAccessCompany = ResourceHelper.getXmlResourceAsObject("registration/requestaccesscompany.xml", ReqAccessCompany.class);
    XlogDetail xlogDetail = ResourceHelper.getResourceAsObject("registration/xlogdetail.json", XlogDetail.class);
    BigDecimal externalRefId = new BigDecimal(reqAccessCompany.getExternalReferenceId());
    Long inttraCompanyId = 123456L;
    when(registrationService.getInttraCompanyId(externalRefId.toPlainString())).thenReturn(inttraCompanyId);
    when(xlogService.getXlogDetail(eq(externalRefId))).thenReturn(xlogDetail);
    when(inttraCompanyDao.requestAccountFoundByExternalId(externalRefId.toPlainString())).thenReturn(false);
    when(inttraCompanyDao.getNextSequenceNumberForESRequestForAccess()).thenReturn(new Random().nextLong());
    when(inttraCompanyDao.approveCompany(any())).thenReturn(ESApproveProcess.builder().responseMessage("REJECTED").build());
    ReqAccessResult reqAccessResult = inttraCompanyService.createAccount(reqAccessCompany);
    assertNotNull(reqAccessResult);
    assertEquals(reqAccessCompany.getExternalReferenceId(), reqAccessResult.getExternalReferenceId());
    assertNotNull(reqAccessResult.getExceptionBlock());
    assertNotNull(reqAccessResult.getExceptionBlock().getException());
    assertEquals(1, reqAccessResult.getExceptionBlock().getException().size());
    assertTrue(reqAccessResult.getExceptionBlock().getException().get(0).getDetail().contains("Company Approval denied: Error: REJECTED"));
    verify(xlogService, times(1)).getXlogDetail(externalRefId);
    verify(inttraCompanyDao, times(1)).insertESRequestForAccess(any());
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessAddress(any());
    verify(inttraCompanyDao, times(1)).insertESRequestForAccessContactInfo(any());
    verify(inttraCompanyDao, times(1)).getInttraCarrierSet();
    verify(inttraCompanyDao, times(1)).insertESRequestAccessCarriers(any());
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESRequestForAccess();
    verify(inttraCompanyDao, times(1)).getNextSequenceNumberForESReqAccessContactInfo();
    verify(inttraCompanyDao, times(1)).approveCompany(any());
    verify(inttraCompanyDao, times(1)).requestAccountFoundByExternalId(externalRefId.toPlainString());
    verify(inttraUserDao, times(1)).getUserIdFromloginName(any());
    verify(inttraUserDao, times(1)).doesUserPasswordExists(any());
    verify(xlogService, times(1)).updateXLOG(any());
    verifyNoMoreInteractions(inttraCompanyDao, inttraUserDao, xlogService);
  }
}

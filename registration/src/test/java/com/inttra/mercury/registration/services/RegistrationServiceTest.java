package com.inttra.mercury.registration.services;

import com.amazonaws.services.dynamodbv2.model.AmazonDynamoDBException;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.model.VersionMismatchException;
import com.inttra.mercury.registration.networkservices.company.CompanyComplianceService;
import com.inttra.mercury.registration.networkservices.company.CompanyService;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import com.inttra.mercury.registration.networkservices.company.model.RpsStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RegistrationServiceTest {

  private RegistrationDao registrationDao;
  private ExecutorService executorService;
  private RegistrationService registrationService;
  private SecurityContext securityContext;
  private CompanyService companyService;
  private CompanyComplianceService companyComplianceService;

  @Before
  public void setUp() throws Exception {
    registrationDao = mock(RegistrationDao.class);
    executorService = mock(ExecutorService.class);
    companyService = mock(CompanyService.class);
    companyComplianceService = mock(CompanyComplianceService.class);

    registrationService = new RegistrationService(registrationDao, executorService, companyService, companyComplianceService);
    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

    RegistrationDetail assignedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/assigned.json"), RegistrationDetail.class);
    RegistrationDetail completedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/completed.json"), RegistrationDetail.class);
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    RegistrationDetail registrationWithInttraCompanyId = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/assigned_inttracompanyid.json"), RegistrationDetail.class);
    RegistrationDetail ofac_passed = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/ofac_passed.json"), RegistrationDetail.class);
    RegistrationDetail ofac_failed = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/ofac_failed.json"), RegistrationDetail.class);



    when(registrationDao.getIndexedRegistrationDetails(RegistrationStatus.SUBMITTED, 60)).thenReturn(Arrays.asList(RegistrationDetail.builder()
            .registrationId(submittedRegistration.getRegistrationId()).build(), RegistrationDetail.builder().registrationId(assignedRegistration.getRegistrationId())
            .assignedToUserId(assignedRegistration.getAssignedToUserId()).build()));
    when(registrationDao.getIndexedRegistrationDetails(RegistrationStatus.COMPLETED, 60)).thenReturn(Arrays.asList(RegistrationDetail.builder()
            .registrationId(completedRegistration.getRegistrationId()).build()));

    when(registrationDao.getRegistrationDetailByID(assignedRegistration.getRegistrationId())).thenReturn(assignedRegistration);
    when(registrationDao.getRegistrationDetailByID(completedRegistration.getRegistrationId())).thenReturn(completedRegistration);
    when(registrationDao.getRegistrationDetailByID(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);
    when(registrationDao.getRegistrationDetailByID(registrationWithInttraCompanyId.getRegistrationId())).thenReturn(registrationWithInttraCompanyId);
    when(registrationDao.getRegistrationDetailByID(ofac_passed.getRegistrationId())).thenReturn(ofac_passed);
    when(registrationDao.getRegistrationDetailByID(ofac_failed.getRegistrationId())).thenReturn(ofac_failed);

  }

  @Test
  public void register() {

    RegistrationDetail request = RegistrationDetail.builder()
            .companyName("TestCompany Name")
            .companyRole("Booker")
            .streetAddress("1 Upper pond road")
            .countryCode("US")
            .countryName("United States")
            .subdivisionName("New Jersey")
            .cityName("Parsippany")
            .cityCode("USPAR")
            .postalCode("07054")
            .firstName("fUser")
            .lastName("lUser")
            .businessEmail("fuser.luser@test.com")
            .phoneNumber("09099989890")
            .preferredLanguage("en")
            .jobLevel("jlevel")
            .jobFunction("jFunction")
            .termsOfServiceChecked(true)
            .communicationConsentChecked(true)
            .build();

    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Answer<RegistrationDetail> registrationDetailAnswer = new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        argument.setVersion(1);
        argument.setHashKey(UUID.randomUUID().toString());
        return argument;
      }
    };
    when(registrationDao.save(any(RegistrationDetail.class))).thenAnswer(registrationDetailAnswer);
    RegistrationDetail response =  registrationService.register(inttraPrincipal, request);

    Assert.assertNotNull(response);
    Assert.assertNotNull(response.getRegistrationId());
    Assert.assertEquals("1", response.getVersion().toString());
    Assert.assertEquals(RegistrationStatus.SUBMITTED, response.getRegistrationStatus());
    Assert.assertNotNull(response.getAudit());
    Assert.assertNotNull(response.getExpiresOn());
    Assert.assertNotNull(response.getActivityMessageLogs());
    Assert.assertEquals(1, response.getActivityMessageLogs().size());

    verify(registrationDao, times(1)).save(any(RegistrationDetail.class));
    verifyNoMoreInteractions(registrationDao);

  }

  @Test(expected = AmazonDynamoDBException.class)
  public void registerException() {

    RegistrationDetail request = RegistrationDetail.builder().build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(registrationDao.save(any(RegistrationDetail.class))).thenThrow(new AmazonDynamoDBException("AmazonDB Exception"));
    RegistrationDetail response =  registrationService.register(inttraPrincipal, request);
  }

  @Test
  public void getAllRegistrationRecords() {

    List<RegistrationDetail> registrationDetailList = registrationService.getAllRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(3, registrationDetailList.size());

    verify(registrationDao, times(9)).getIndexedRegistrationDetails(any(RegistrationStatus.class), eq(60));
    verify(registrationDao, times(3)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);

  }

  @Test
  public void getAllOpenedRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllOpenedRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(2, registrationDetailList.size());

    verify(registrationDao, times(7)).getIndexedRegistrationDetails(any(RegistrationStatus.class), eq(60));
    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void getAllAssignedToUserRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllAssignedToUserRegistrationRecords("100320");
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetailList.get(0).getRegistrationStatus());
    Assert.assertEquals("100320", registrationDetailList.get(0).getAssignedToUserId());

    verify(registrationDao, times(7)).getIndexedRegistrationDetails(any(RegistrationStatus.class), eq(60));
    verify(registrationDao, times(1)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void getAllUnassignedRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllUnassignedRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetailList.get(0).getRegistrationStatus());
    Assert.assertTrue(Strings.isNullOrEmpty(registrationDetailList.get(0).getAssignedToUserId()));

    verify(registrationDao, times(7)).getIndexedRegistrationDetails(any(RegistrationStatus.class), eq(60));
    verify(registrationDao, times(1)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void getAllRegistrationStatusWithTerminalStatus() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllRegistrationStatusWithTerminalStatus();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.COMPLETED, registrationDetailList.get(0).getRegistrationStatus());

    verify(registrationDao, times(2)).getIndexedRegistrationDetails(any(RegistrationStatus.class), eq(60));
    verify(registrationDao, times(1)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void getRegistrationDetailForId() {
    RegistrationDetail registrationDetail = registrationService.getRegistrationDetailForId("bb8e695a-0e94-4d55-8b39-bc4f6eb63831");
    Assert.assertNotNull(registrationDetail);
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetail.getRegistrationStatus());
    verify(registrationDao, times(1)).getRegistrationDetailByID(anyString());
    verifyNoMoreInteractions(registrationDao);

  }

  @Test
  public void assignUser() throws IOException {

    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    when(registrationDao.getRegistrationDetailByID(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);

    AssignUserRequest assignUserRequest = AssignUserRequest.builder()
            .registrationId(submittedRegistration.getRegistrationId())
            .assignToUserId("100320")
            .assignToUserName("TestUser")
            .versionNumber(submittedRegistration.getVersion())
            .build();

    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail result = registrationService.assignUser(inttraPrincipal, assignUserRequest);

    ArgumentCaptor<RegistrationDetail> registrationDetailArgumentCaptor = ArgumentCaptor.forClass(RegistrationDetail.class);
    verify(registrationDao).update(registrationDetailArgumentCaptor.capture());
    RegistrationDetail updateObj = registrationDetailArgumentCaptor.getValue();
    Assert.assertNotNull(updateObj);
    Assert.assertEquals(updateObj.getRegistrationId(), submittedRegistration.getRegistrationId());
    Assert.assertEquals("100320", updateObj.getAssignedToUserId());
    Assert.assertNotNull(updateObj.getAudit());
    Assert.assertNotNull(updateObj.getAudit().getLastModifiedDateUtc());
    Assert.assertEquals(2, updateObj.getActivityMessageLogs().size());
  }

  @Test(expected = VersionMismatchException.class)
  public void assignUser_VersionMismatch() throws IOException {

    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    when(registrationDao.getRegistrationDetailByID(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);
    when(registrationDao.update(any(RegistrationDetail.class))).thenAnswer(new Answer<Object>() {
      @Override
      public Object answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        if(argument.getVersion() == 2) {
          throw new ConditionalCheckFailedException("Version did not match the original message");
        }
        return argument;
      }
    });

    AssignUserRequest assignUserRequest = AssignUserRequest.builder()
            .registrationId(submittedRegistration.getRegistrationId())
            .assignToUserId("100320")
            .assignToUserName("TestUser")
            .versionNumber(2)
            .build();

    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail result = registrationService.assignUser(inttraPrincipal, assignUserRequest);

  }

  @Test
  public void assignInttraCompanyIdToRegistration() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Long inttraCompanyId = 888888L;
    when(companyService.generateInttraCompanyId()).thenReturn(inttraCompanyId);
    when(registrationDao.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(inttraCompanyId.toString(), argument.getInttraCompanyId());
        return argument;
      }
    });

    RegistrationDetail updatedRegistrationDetail = registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "bb8e695a-0e94-4d55-8b39-bc4f6eb63831", 1);
    Assert.assertNotNull(updatedRegistrationDetail);

    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(1)).update(any(RegistrationDetail.class));
    verify(companyService, times(1)).generateInttraCompanyId();

    verifyNoMoreInteractions(registrationDao, companyService);
  }

  @Test(expected = NotFoundException.class)
  public void assignInttraCompanyIdToRegistration_Exception1() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "NOTFOUND", 1);
  }

  @Test(expected = RuntimeException.class)
  public void assignInttraCompanyIdToRegistration_Exception2() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "bb8e695a-0e94-4d55-8b39-bc4f6eb63831", 1);
  }

  @Test(expected = VersionMismatchException.class)
  public void assignInttraCompanyIdToRegistration_Exception3() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "bb8e695a-0e94-4d55-8b39-bc4f6eb63831", 2);
  }

  @Test
  public void doComplianceCheck_Pass() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(companyComplianceService.doCompanyCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
    when(registrationDao.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_PASSED, argument.getRegistrationStatus());
        return argument;
      }
    });

    registrationService.doComplianceCheck(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 1);
    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(1)).update(any(RegistrationDetail.class));
    verify(companyComplianceService, times(1)).doCompanyCompliance(any(NPComplianceRequest.class));

    verifyNoMoreInteractions(registrationDao, companyComplianceService);
  }

  @Test
  public void doComplianceCheck_Failed() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(companyComplianceService.doCompanyCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.HOLD).build());
    when(registrationDao.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_FAILED, argument.getRegistrationStatus());
        return argument;
      }
    });

    registrationService.doComplianceCheck(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 1);
    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(1)).update(any(RegistrationDetail.class));
    verify(companyComplianceService, times(1)).doCompanyCompliance(any(NPComplianceRequest.class));

    verifyNoMoreInteractions(registrationDao, companyComplianceService);
  }

  @Test(expected = NotFoundException.class)
  public void doCompliance_Exception1() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.doComplianceCheck(inttraPrincipal, "NOTFOUND", 1);
  }

  @Test(expected = RuntimeException.class)
  public void doCompanyCompliance_Exception2() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 1);
  }

  @Test(expected = VersionMismatchException.class)
  public void doCompanyCompliance_Exception3() throws IOException {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 2);
  }

  @Test
  public void createCompany() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(registrationDao.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.COMPANY_CREATED, argument.getRegistrationStatus());
        return argument;
      }
    });
    registrationService.createCompany(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63832", 1);
    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(1)).update(any(RegistrationDetail.class));
    verify(companyService, times(1)).createCompany(any(CompanyCreationRequest.class));
    verifyNoMoreInteractions(registrationDao, companyService);
  }

  @Test(expected = IllegalStateException.class)
  public void createCompany_Exception1() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.createCompany(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63834", 1);
  }

  @Test(expected = VersionMismatchException.class)
  public void createCompany_Exception2() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.createCompany(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63832", 2);
  }

  @Test
  public void updateRegistration() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(1)
            .build();

    when(registrationDao.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_PASSED, argument.getRegistrationStatus());
        Assert.assertEquals(2, registrationDetailToBeUpdated.getActivityMessageLogs().size());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedById());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedDateUtc());
        return argument;
      }
    });

    registrationService.updateRegistration(inttraPrincipal, registrationDetailToBeUpdated, false);
    verify(registrationDao, times(2)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(1)).update(any(RegistrationDetail.class));
    verifyNoMoreInteractions(registrationDao);

  }

  @Test
  public void updateRegistrationWithOfaccheck() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(1)
            .build();
    when(companyComplianceService.doCompanyCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
    registrationService.updateRegistration(inttraPrincipal, registrationDetailToBeUpdated, true);
    verify(registrationDao, times(3)).getRegistrationDetailByID(anyString());
    verify(registrationDao, times(2)).update(any(RegistrationDetail.class));
    verify(companyComplianceService, times(1)).doCompanyCompliance(any(NPComplianceRequest.class));
    verifyNoMoreInteractions(registrationDao, companyComplianceService);
  }

  @Test(expected = IllegalArgumentException.class)
  public void updateRegistration_Exception1() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(1)
            .build();
    registrationService.updateRegistration(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = NotFoundException.class)
  public void updateRegistration_Exception2() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("Not Found")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(1)
            .build();
    registrationService.updateRegistration(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = VersionMismatchException.class)
  public void updateRegistration_Exception3() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(4)
            .build();
    registrationService.updateRegistration(inttraPrincipal, registrationDetailToBeUpdated, false);
  }
}

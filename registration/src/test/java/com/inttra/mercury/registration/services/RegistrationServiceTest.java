package com.inttra.mercury.registration.services;

import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.model.CompanyRole;
import com.inttra.mercury.registration.exceptions.VersionMismatchException;
import com.inttra.mercury.registration.networkservices.blacklist.BlackListService;
import com.inttra.mercury.registration.networkservices.company.CompanyComplianceService;
import com.inttra.mercury.registration.networkservices.company.CompanyService;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import com.inttra.mercury.registration.networkservices.company.model.CompanyDomainWhitelist;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import com.inttra.mercury.registration.networkservices.company.model.RpsStatus;
import com.inttra.mercury.registration.networkservices.domainwhitelist.DomainWhitelistService;
import com.inttra.mercury.registration.networkservices.networkparticipant.NetworkParticipantService;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import com.inttra.mercury.registration.networkservices.user.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.ws.rs.BadRequestException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

public class RegistrationServiceTest {

  private ExecutorService executorService;
  private RegistrationService registrationService;
  private SecurityContext securityContext;
  private CompanyService companyService;
  private CompanyComplianceService companyComplianceService;
  private RegistrationDetailService registrationDetailService;
  private EmailSender emailSender;
  private UserService userService;

  private BlackListService blackListService;
  private DomainWhitelistService domainWhitelistService;
  private UIConfigurationService uiConfigurationService;
  private NetworkParticipantService networkParticipantService;

  @Before
  public void setUp() throws Exception {

    executorService = mock(ExecutorService.class);
    companyService = mock(CompanyService.class);
    companyComplianceService = mock(CompanyComplianceService.class);
    registrationDetailService = mock(RegistrationDetailService.class);
    emailSender = mock(EmailSender.class);
    userService = mock(UserService.class);
    blackListService = mock(BlackListService.class);
    domainWhitelistService = mock(DomainWhitelistService.class);
    uiConfigurationService = mock(UIConfigurationService.class);
    networkParticipantService = mock(NetworkParticipantService.class);
    registrationService = new RegistrationService(executorService, companyService,
            companyComplianceService, registrationDetailService, emailSender, userService,blackListService,domainWhitelistService,uiConfigurationService, networkParticipantService);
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


    List<RegistrationDetail> indexedResultListForSubmitted = Arrays.asList(
            RegistrationDetail.builder().registrationId(submittedRegistration.getRegistrationId()).build(),
            RegistrationDetail.builder().registrationId(assignedRegistration.getRegistrationId()).assignedToUserId("100320").build());

    List<RegistrationDetail> indexedResultListForCompleted = Arrays.asList(
            RegistrationDetail.builder().registrationId(completedRegistration.getRegistrationId()).build());

    when(registrationDetailService.getIndexed(RegistrationStatus.SUBMITTED, 60)).thenReturn(indexedResultListForSubmitted);
    when(registrationDetailService.getIndexed(RegistrationStatus.COMPLETED, 60)).thenReturn(indexedResultListForCompleted);

    when(registrationDetailService.findAll(eq(indexedResultListForSubmitted))).thenReturn(Arrays.asList(submittedRegistration, assignedRegistration));
    when(registrationDetailService.findAll(eq(Arrays.asList(RegistrationDetail.builder()
            .registrationId(submittedRegistration.getRegistrationId()).build()))))
            .thenReturn(Arrays.asList(submittedRegistration));
    when(registrationDetailService.findAll(eq(Arrays.asList(RegistrationDetail.builder()
            .registrationId(assignedRegistration.getRegistrationId()).assignedToUserId("100320").build()))))
            .thenReturn(Arrays.asList(assignedRegistration));


    when(registrationDetailService.findAll(eq(indexedResultListForCompleted))).thenReturn(Arrays.asList(completedRegistration));


    when(registrationDetailService.get(assignedRegistration.getRegistrationId())).thenReturn(assignedRegistration);
    when(registrationDetailService.get(completedRegistration.getRegistrationId())).thenReturn(completedRegistration);
    when(registrationDetailService.get(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);
    when(registrationDetailService.get(registrationWithInttraCompanyId.getRegistrationId())).thenReturn(registrationWithInttraCompanyId);
    when(registrationDetailService.get(ofac_passed.getRegistrationId())).thenReturn(ofac_passed);
    when(registrationDetailService.get(ofac_failed.getRegistrationId())).thenReturn(ofac_failed);

    when(registrationDetailService.supplementAndUpdate(any(), any(), any())).thenCallRealMethod();
    when(registrationDetailService.validateAndGet(anyString(), any())).thenCallRealMethod();
    when(registrationDetailService.validateAndGet(anyString(), any(), anyString())).thenCallRealMethod();
    when(registrationDetailService.validateAndUpdate(any(RegistrationDetail.class), any(InttraPrincipal.class))).thenCallRealMethod();
    when(registrationDetailService.validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class))).thenCallRealMethod();
    when(userService.createUser(any(User.class))).thenReturn(User.builder().userId(1001).build());
  }

  @Test
  public void register() throws IOException {

    RegistrationDetail request = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/request.json"), RegistrationDetail.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Answer<RegistrationDetail> registrationDetailAnswer = new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
  argument.setVersion(1);
  argument.setRegistrationId(UUID.randomUUID().toString());
        return argument;
      }
    };
    when(registrationDetailService.save(any(RegistrationDetail.class))).thenAnswer(registrationDetailAnswer);
    RegistrationDetail response =  registrationService.register(inttraPrincipal, request);

    assertNotNull(response);
    assertNotNull(response.getRegistrationId());
    assertEquals("1", response.getVersion().toString());
    assertEquals(RegistrationStatus.SUBMITTED, response.getRegistrationStatus());
    assertNotNull(response.getAudit());
    assertNotNull(response.getExpiresOn());
    assertNotNull(response.getActivityMessageLogs());
    assertEquals(1, response.getActivityMessageLogs().size());

    verify(registrationDetailService, times(1)).save(any(RegistrationDetail.class));
    verifyNoMoreInteractions(registrationDetailService);

  }

  @Test(expected = BadRequestException.class)
  public void register_shouldThrowBadRequestExceptionForScacCodeOnNonCarrierRole() {
    RegistrationDetail request = RegistrationDetail.builder()
      .companyRole(CompanyRole.Freight_Forwarder) // Not a carrier role
      .scacCode("SCAC123")
      .companyName("Test Forwarder")
      .registrationId("reg-001")
      .build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.register(inttraPrincipal, request);
  }

  @Test
  public void register_shouldAllowScacCodeForCarrierRole() {
    RegistrationDetail request = RegistrationDetail.builder()
      .companyRole(CompanyRole.Carrier_NVO) // Carrier role
      .scacCode("SCAC456")
      .companyName("Test Carrier")
      .registrationId("reg-002")
      .build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

    Answer<RegistrationDetail> registrationDetailAnswer = new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
  argument.setVersion(1);
  argument.setRegistrationId(UUID.randomUUID().toString());
        return argument;
      }
    };
    when(registrationDetailService.save(any(RegistrationDetail.class))).thenAnswer(registrationDetailAnswer);

    RegistrationDetail response = registrationService.register(inttraPrincipal, request);

    assertNotNull(response);
    assertEquals(RegistrationStatus.SUBMITTED, response.getRegistrationStatus());
    assertEquals("SCAC456", response.getScacCode());
  }

  @Test
  public void getAllRegistrationRecords() {

    List<RegistrationDetail> registrationDetailList = registrationService.getAllRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(3, registrationDetailList.size());

    verify(registrationDetailService, times(15)).getIndexed(any(RegistrationStatus.class), eq(60));
    verify(registrationDetailService, times(2)).findAll(anyList());
    verifyNoMoreInteractions(registrationDetailService);

  }

  @Test
  public void getAllOpenedRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllOpenedRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(2, registrationDetailList.size());

    verify(registrationDetailService, times(13)).getIndexed(any(RegistrationStatus.class), eq(60));
    verify(registrationDetailService, times(1)).findAll(anyList());
    verifyNoMoreInteractions(registrationDetailService);
  }

  @Test
  public void getAllAssignedToUserRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllAssignedToUserRegistrationRecords("100320");
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetailList.get(0).getRegistrationStatus());
    Assert.assertEquals("100320", registrationDetailList.get(0).getAssignedToUserId());

    verify(registrationDetailService, times(13)).getIndexed(any(RegistrationStatus.class), eq(60));
    verify(registrationDetailService, times(1)).findAll(anyList());
    verifyNoMoreInteractions(registrationDetailService);
  }

  @Test
  public void getAllUnassignedRegistrationRecords() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllUnassignedRegistrationRecords();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetailList.get(0).getRegistrationStatus());
    Assert.assertTrue(Strings.isNullOrEmpty(registrationDetailList.get(0).getAssignedToUserId()));

    verify(registrationDetailService, times(13)).getIndexed(any(RegistrationStatus.class), eq(60));
    verify(registrationDetailService, times(1)).findAll(anyList());
    verifyNoMoreInteractions(registrationDetailService);
  }

  @Test
  public void getAllRegistrationStatusWithTerminalStatus() {
    List<RegistrationDetail> registrationDetailList = registrationService.getAllRegistrationStatusWithTerminalStatus();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(1, registrationDetailList.size());
    Assert.assertEquals(RegistrationStatus.COMPLETED, registrationDetailList.get(0).getRegistrationStatus());

    verify(registrationDetailService, times(2)).getIndexed(any(RegistrationStatus.class), eq(60));
    verify(registrationDetailService, times(1)).findAll(anyList());
    verifyNoMoreInteractions(registrationDetailService);
  }

  @Test
  public void getRegistrationDetailForId() {
    RegistrationDetail registrationDetail = registrationService.get("bb8e695a-0e94-4d55-8b39-bc4f6eb63831");
    Assert.assertNotNull(registrationDetail);
    Assert.assertEquals(RegistrationStatus.SUBMITTED, registrationDetail.getRegistrationStatus());
    verify(registrationDetailService, times(1)).get(anyString());
    verifyNoMoreInteractions(registrationDetailService);

  }

  @Test
  public void assignUser() throws IOException {

    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    when(registrationDetailService.get(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);

    AssignUserRequest assignUserRequest = AssignUserRequest.builder()
            .registrationId(submittedRegistration.getRegistrationId())
            .assignToUserId("100320")
            .assignToUserName("TestUser")
            .versionNumber(submittedRegistration.getVersion())
            .build();

    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail result = registrationService.assignUser(inttraPrincipal, assignUserRequest);

    ArgumentCaptor<RegistrationDetail> registrationDetailArgumentCaptor = ArgumentCaptor.forClass(RegistrationDetail.class);
    verify(registrationDetailService).update(registrationDetailArgumentCaptor.capture());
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
    when(registrationDetailService.get(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);
    when(registrationDetailService.update(any(RegistrationDetail.class))).thenAnswer(new Answer<Object>() {
      @Override
      public Object answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        if(argument.getVersion() == 2) {
          throw ConditionalCheckFailedException.builder().message("Version did not match the original message").build();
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

    when(registrationDetailService.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(inttraCompanyId.toString(), argument.getInttraCompanyId());
        return argument;
      }
    });

    RegistrationDetail updatedRegistrationDetail = registrationService.assignInttraCompanyIdToRegistration(inttraPrincipal, "bb8e695a-0e94-4d55-8b39-bc4f6eb63831", 1);
    Assert.assertNotNull(updatedRegistrationDetail);

    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(1)).update(any(RegistrationDetail.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class));
    verify(registrationDetailService, times(1)).supplementAndUpdate(any(RegistrationDetail.class), any(RegistrationDetail.class), any(InttraPrincipal.class));
    verify(companyService, times(1)).generateInttraCompanyId();
    verifyNoMoreInteractions(registrationDetailService, companyService);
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
    when(registrationDetailService.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_PASSED, argument.getRegistrationStatus());
        return argument;
      }
    });

    registrationService.doComplianceCheck(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 3);
    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(1)).update(any(RegistrationDetail.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class), anyString());
    verify(registrationDetailService, times(1)).supplementAndUpdate(any(RegistrationDetail.class), any(RegistrationDetail.class), any(InttraPrincipal.class));
    verify(companyComplianceService, times(1)).doCompanyCompliance(any(NPComplianceRequest.class));

    verifyNoMoreInteractions(registrationDetailService, companyComplianceService);
  }

  @Test
  public void doComplianceCheck_Failed() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(companyComplianceService.doCompanyCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.HOLD).build());
    when(registrationDetailService.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_FAILED, argument.getRegistrationStatus());
        return argument;
      }
    });

    registrationService.doComplianceCheck(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63831", 3);
    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(1)).update(any(RegistrationDetail.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class), anyString());
    verify(registrationDetailService, times(1)).supplementAndUpdate(any(RegistrationDetail.class), any(RegistrationDetail.class), any(InttraPrincipal.class));
    verify(companyComplianceService, times(1)).doCompanyCompliance(any(NPComplianceRequest.class));

    verifyNoMoreInteractions(registrationDetailService, companyComplianceService);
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
  public void createCompany() throws Exception {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    List<RegistrationStatus> updatedStatuses = new ArrayList<>();
    CompanyDomainWhitelist companyDomainWhitelist = new CompanyDomainWhitelist();
    companyDomainWhitelist.setDomain("test.com");
    companyDomainWhitelist.setInttraCompanyId(802441);
    when(domainWhitelistService.addCompanyDomainWhitelist(anyString(),anyString())).thenReturn(companyDomainWhitelist);
    when(registrationDetailService.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        if(argument.getRegistrationStatus() != null) {
          updatedStatuses.add(argument.getRegistrationStatus());
        }
        argument.setInttraCompanyId("101010");
        argument.setPreferredLanguage("tr");
        return argument;
      }
    });
    registrationService.approve(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63832", 3);
    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(5)).update(any(RegistrationDetail.class));
    verify(companyService, times(1)).createCompany(any(CompanyCreationRequest.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class), anyString());
    verify(registrationDetailService, times(5)).supplementAndUpdate(any(RegistrationDetail.class), any(RegistrationDetail.class), any(InttraPrincipal.class));
    verify(domainWhitelistService,times(1)).addCompanyDomainWhitelist(anyString(),anyString());
    verifyNoMoreInteractions(registrationDetailService, companyService);
    Assert.assertTrue(updatedStatuses.equals(Arrays.asList(RegistrationStatus.COMPANY_CREATED, RegistrationStatus.DOMAIN_WHITELISTED,RegistrationStatus.USER_CREATED, RegistrationStatus.COMPLETED)));
  }

  @Test
  public void testCreateCompany_UserCreation_Skipped_WhenE2ProxyFlagIsEnabled() throws Exception {
    // Mock E2Proxy flag to be enabled (true)
    when(uiConfigurationService.getE2ProxyFlagEnabled()).thenReturn(true);

    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    List<RegistrationStatus> updatedStatuses = new ArrayList<>();
    CompanyDomainWhitelist companyDomainWhitelist = new CompanyDomainWhitelist();
    companyDomainWhitelist.setDomain("test.com");
    companyDomainWhitelist.setInttraCompanyId(802441);

    when(domainWhitelistService.addCompanyDomainWhitelist(anyString(), anyString())).thenReturn(companyDomainWhitelist);
    when(registrationDetailService.update(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        if (argument.getRegistrationStatus() != null) {
          updatedStatuses.add(argument.getRegistrationStatus());
        }
        argument.setInttraCompanyId("101010");
        argument.setPreferredLanguage("tr");
        return argument;
      }
    });

//Call approve method
    registrationService.approve(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63832", 3);

    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(4)).update(any(RegistrationDetail.class));
    verify(companyService, times(1)).createCompany(any(CompanyCreationRequest.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class), anyString());
    verify(registrationDetailService, times(4)).supplementAndUpdate(any(RegistrationDetail.class), any(RegistrationDetail.class), any(InttraPrincipal.class));
    verify(domainWhitelistService, times(1)).addCompanyDomainWhitelist(anyString(), anyString());

    // Verify user creation skipped when E2Proxy flag is enabled
    verify(userService, never()).createUser(any());

    verifyNoMoreInteractions(registrationDetailService, companyService, userService);

    Assert.assertTrue(updatedStatuses.equals(Arrays.asList(
            RegistrationStatus.COMPANY_CREATED,
            RegistrationStatus.DOMAIN_WHITELISTED,
            RegistrationStatus.COMPLETED
    )));
  }



  @Test(expected = IllegalStateException.class)
  public void createCompany_Exception1() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.approve(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63834", 3);
  }

  @Test(expected = VersionMismatchException.class)
  public void createCompany_Exception2() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.approve(inttraPrincipal, "ba8e635a-0e94-4d55-8b39-bc4f6eb63832", 2);
  }

  @Test
  public void updateRegistration() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .logMessage(logMessage)
            .version(3)
            .build();

    when(registrationDetailService.save(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_FAILED, argument.getRegistrationStatus());
        Assert.assertEquals(4, registrationDetailToBeUpdated.getActivityMessageLogs().size());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedById());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedDateUtc());
        return argument;
      }
    });

    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
    verify(registrationDetailService, times(1)).get(anyString());
    verify(registrationDetailService, times(1)).save(any(RegistrationDetail.class));
    verify(registrationDetailService, times(1)).validateAndGet(anyString(), any(Integer.class), anyString());
    verify(registrationDetailService, times(1)).validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class));
    verifyNoMoreInteractions(registrationDetailService);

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
    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }


  @Test(expected = VersionMismatchException.class)
  public void updateRegistration_Exception2() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String logMessage = "Registration Status Override";
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage(logMessage)
            .version(4)
            .build();
    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = BadRequestException.class)
  public void testBlacklistedEmailThrowsBadRequestException() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail persistedRegistrationDetail = RegistrationDetail.builder()
        .registrationId("reg-123")
        .businessEmail("blacklisted@e2open.com")
        .registrationStatus(RegistrationStatus.OFAC_PASSED)
        .version(1)
        .build();

    // Mock the registration detail service to return the persisted registration detail
    when(registrationDetailService.validateAndGet(eq("reg-123"), eq(1), anyString()))
        .thenReturn(persistedRegistrationDetail);

    // Mock blacklist service to return true for the email
    when(blackListService.isEmailBlackListed("blacklisted@e2open.com")).thenReturn(true);

    // Act & Assert: approve should throw BadRequestException due to blacklisted email
    registrationService.approve(inttraPrincipal, "reg-123", 1);
  }

  @Test
  public void updateRegistration_shouldTrimScacCode() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-200")
            .companyRole(CompanyRole.Carrier_NVO)
            .scacCode("  AB12  ")
            .version(1)
            .build();

    when(registrationDetailService.validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class)))
      .thenAnswer(invocation -> {
        RegistrationDetail arg = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals("AB12", arg.getScacCode());
        return arg;
      });

    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test
  public void updateRegistration_shouldRemoveScacCodeForNonCarrierRole() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-201")
            .companyRole(CompanyRole.Freight_Forwarder)
            .scacCode("SCAC789")
            .version(1)
            .build();

    when(registrationDetailService.validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class)))
      .thenAnswer(invocation -> {
        RegistrationDetail arg = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertNull(arg.getScacCode());
        return arg;
      });

    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test
  public void updateRegistration_shouldAllowScacCodeForCarrierRole() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-202")
            .companyRole(CompanyRole.Carrier_VO)
            .scacCode("SCAC999")
            .version(1)
            .build();

    when(registrationDetailService.validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class)))
      .thenAnswer(invocation -> {
        RegistrationDetail arg = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals("SCAC999", arg.getScacCode());
        return arg;
      });

    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test
  public void updateRegistration_shouldHandleNullScacCode() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-203")
            .companyRole(CompanyRole.Carrier_VO)
            .scacCode(null)
            .version(1)
            .build();

    when(registrationDetailService.validateAndOverride(any(RegistrationDetail.class), any(InttraPrincipal.class)))
      .thenAnswer(invocation -> {
        RegistrationDetail arg = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertNull(arg.getScacCode());
        return arg;
      });

    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void updateRegistration_shouldThrowExceptionForEmptyRegistrationId() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("")
            .companyRole(CompanyRole.Carrier_VO)
            .scacCode("SCAC123")
            .version(1)
            .build();
    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = BadRequestException.class)
  public void register_shouldThrowBadRequestExceptionForScacCodeWithSpaces() {
    RegistrationDetail request = RegistrationDetail.builder()
      .companyRole(CompanyRole.Carrier_NVO)
      .scacCode("AB 12")
      .companyName("Test Carrier")
      .registrationId("reg-003")
      .build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.register(inttraPrincipal, request);
  }

  @Test(expected = BadRequestException.class)
  public void register_shouldThrowBadRequestExceptionForScacCodeWithNonAlphanumeric() {
    RegistrationDetail request = RegistrationDetail.builder()
      .companyRole(CompanyRole.Carrier_NVO)
      .scacCode("AB@12")
      .companyName("Test Carrier")
      .registrationId("reg-004")
      .build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    registrationService.register(inttraPrincipal, request);
  }

  @Test(expected = BadRequestException.class)
  public void update_shouldThrowBadRequestExceptionForScacCodeWithSpaces() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-300")
            .companyRole(CompanyRole.Carrier_NVO)
            .scacCode("A B12")
            .version(1)
            .build();
    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }

  @Test(expected = BadRequestException.class)
  public void update_shouldThrowBadRequestExceptionForScacCodeWithNonAlphanumeric() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("reg-301")
            .companyRole(CompanyRole.Carrier_NVO)
            .scacCode("AB#12")
            .version(1)
            .build();
    registrationService.update(inttraPrincipal, registrationDetailToBeUpdated, false);
  }


}

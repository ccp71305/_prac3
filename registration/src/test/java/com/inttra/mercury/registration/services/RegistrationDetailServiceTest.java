package com.inttra.mercury.registration.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;
import com.inttra.mercury.registration.exceptions.AssigneeMismatchException;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.exceptions.VersionMismatchException;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RegistrationDetailServiceTest {

  private RegistrationDao registrationDao;
  private RegistrationDetailService registrationDetailService;
  private SecurityContext securityContext;


  @Before
  public void setUp() throws Exception {

    registrationDao = mock(RegistrationDao.class);
    securityContext = mock(SecurityContext.class);
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    RegistrationDetail assignedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/assigned.json"), RegistrationDetail.class);

    when(registrationDao.getRegistrationDetailByID(submittedRegistration.getRegistrationId())).thenReturn(submittedRegistration);
    when(registrationDao.getRegistrationDetailByID(assignedRegistration.getRegistrationId())).thenReturn(assignedRegistration);
    when(registrationDao.getIndexedRegistrationDetails(RegistrationStatus.SUBMITTED, 60)).thenReturn(Arrays.asList(RegistrationDetail.builder()
            .registrationId(submittedRegistration.getRegistrationId()).build(), RegistrationDetail.builder().registrationId(assignedRegistration.getRegistrationId())
            .assignedToUserId(assignedRegistration.getAssignedToUserId()).build()));
    registrationDetailService = new RegistrationDetailService(registrationDao);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

    when(registrationDao.export()).thenReturn(Arrays.asList(submittedRegistration, assignedRegistration));
  }

  @Test
  public void get() {
      RegistrationDetail registrationDetail = registrationDetailService.get("bb8e695a-0e94-4d55-8b39-bc4f6eb63831");
      assertNotNull(registrationDetail);
      assertEquals("bb8e695a-0e94-4d55-8b39-bc4f6eb63831", registrationDetail.getRegistrationId());
      verify(registrationDao, times(1)).getRegistrationDetailByID(anyString());
      verifyNoMoreInteractions(registrationDao);
  }

  @Test(expected = NotFoundException.class)
  public void get_Exception() {
    RegistrationDetail registrationDetail = registrationDetailService.get("NOT FOUND");
  }

  @Test
  public void getIndexed() {
    List<RegistrationDetail> indexedList = registrationDetailService.getIndexed(RegistrationStatus.SUBMITTED, 60);
    verify(registrationDao, times(1)).getIndexedRegistrationDetails(eq(RegistrationStatus.SUBMITTED), eq(60));
    verifyNoMoreInteractions(registrationDao);
    assertNotNull(indexedList);
    assertEquals(2, indexedList.size());
  }

  @Test
  public void getIndexed_NoData() {
    List<RegistrationDetail> indexedList = registrationDetailService.getIndexed(RegistrationStatus.OFAC_PASSED, 60);
    verify(registrationDao, times(1)).getIndexedRegistrationDetails(eq(RegistrationStatus.OFAC_PASSED), eq(60));
    verifyNoMoreInteractions(registrationDao);
    assertNotNull(indexedList);
    assertEquals(0, indexedList.size());
  }

  @Test
  public void getIndexed_Exception1() {
    try {
      List<RegistrationDetail> indexedList = registrationDetailService.getIndexed(null, 60);
      Assert.fail();
    }
    catch (IllegalArgumentException iae) {

    }
    verifyNoInteractions(registrationDao);
  }

  @Test
  public void getIndexed_Exception2() {
    try {
      List<RegistrationDetail> indexedList = registrationDetailService.getIndexed(RegistrationStatus.SUBMITTED, -1);
      Assert.fail();
    }
    catch (IllegalArgumentException iae) {

    }
    verifyNoInteractions(registrationDao);
  }

  @Test
  public void validateAndGet() {
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, 3, "100320");
    assertNotNull(registrationDetail);
    assertEquals(registrationId, registrationDetail.getRegistrationId());
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateAndGet_IllegalArgument1() {
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, null, "100320");
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateAndGet_IllegalArgument2() {
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, 1, null);
  }

  @Test(expected = VersionMismatchException.class)
  public void validateAndGet_VersionMismatchException() {
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, 1, "100320");
  }

  @Test(expected = AssigneeMismatchException.class)
  public void validateAndGet_AssigneeMismatchException() {
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, 3, "UNKNOWN");
  }


  @Test
  public void save() throws IOException {
    RegistrationDetail registrationRequest = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/request.json"), RegistrationDetail.class);
    Answer<RegistrationDetail> registrationDetailAnswer = new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        argument.setVersion(1);
        argument.setRegistrationId(UUID.randomUUID().toString());
        return argument;
      }
    };
    when(registrationDao.save(registrationRequest)).thenAnswer(registrationDetailAnswer);
    
    // Mock getRegistrationDetailByID to return the saved registration (needed for version fetch)
    when(registrationDao.getRegistrationDetailByID(any(String.class))).thenAnswer(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        String regId = invocation.getArgument(0, String.class);
        RegistrationDetail saved = RegistrationDetail.builder()
                .registrationId(regId)
                .version(1)
                .build();
        return saved;
      }
    });
    
    RegistrationDetail savedRegistration = registrationDetailService.save(registrationRequest);
    assertNotNull(savedRegistration);
    assertNotNull(savedRegistration.getRegistrationId());
    assertNotNull(savedRegistration.getVersion());
    verify(registrationDao, times(1)).save(any(RegistrationDetail.class));
    verify(registrationDao, times(1)).getRegistrationDetailByID(any(String.class));
    verifyNoMoreInteractions(registrationDao);
  }

  @Test(expected = DynamoDbException.class)
  public void saveException() throws IOException {
    RegistrationDetail registrationRequest = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/request.json"), RegistrationDetail.class);
    when(registrationDao.save(registrationRequest)).thenThrow(DynamoDbException.builder().message("Amazon DB Exception").build());
    registrationDetailService.save(registrationRequest);
  }

  @Test
  public void supplementAndUpdate() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage("Registration Status Override")
            .version(1)
            .build();

  when(registrationDao.save(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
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
    RegistrationDetail registrationDetailFromDB = registrationDetailService.get("bb8e695a-0e94-4d55-8b39-bc4f6eb63831");
    registrationDetailService.supplementAndUpdate(registrationDetailToBeUpdated, registrationDetailFromDB, inttraPrincipal);

  }

  @Test
  public void validateAndUpdate() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("09403d2d-d813-4aaf-9a8d-c3caa3845a63")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage("Registration Status Override")
            .version(3)
            .build();

  when(registrationDao.save(any(RegistrationDetail.class))).then(new Answer<RegistrationDetail>() {
      @Override
      public RegistrationDetail answer(InvocationOnMock invocation) throws Throwable {
        RegistrationDetail argument = invocation.getArgument(0, RegistrationDetail.class);
        Assert.assertEquals(RegistrationStatus.OFAC_PASSED, argument.getRegistrationStatus());
        Assert.assertEquals(4, registrationDetailToBeUpdated.getActivityMessageLogs().size());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedById());
        Assert.assertNotNull(registrationDetailToBeUpdated.getAudit().getLastModifiedDateUtc());
        return argument;
      }
    });
    registrationDetailService.validateAndUpdate(registrationDetailToBeUpdated, inttraPrincipal);
  }

  @Test(expected = NotFoundException.class)
  public void validateAndUpdate_Exception() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("ba8e635a-0e94-4d55-8b39-bc4f6eb63834")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage("Registration Status Override")
            .version(3)
            .build();
    registrationDetailService.validateAndUpdate(registrationDetailToBeUpdated, inttraPrincipal);
  }

  @Test(expected = VersionMismatchException.class)
  public void validateAndUpdate_Exception2() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("bb8e695a-0e94-4d55-8b39-bc4f6eb63831")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage("Registration Status Override")
            .version(3)
            .build();
    registrationDetailService.validateAndUpdate(registrationDetailToBeUpdated, inttraPrincipal);
  }

  @Test(expected = AssigneeMismatchException.class)
  public void validateAndUpdate_Exception3() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToBeUpdated = RegistrationDetail.builder()
            .registrationId("bb8e695a-0e94-4d55-8b39-bc4f6eb63831")
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .logMessage("Registration Status Override")
            .version(1)
            .build();
    registrationDetailService.validateAndUpdate(registrationDetailToBeUpdated, inttraPrincipal);
  }

  @Test
  public void export() {
    List<RegistrationDetail> registrationDetailList = registrationDetailService.export();
    Assert.assertNotNull(registrationDetailList);
    Assert.assertEquals(2, registrationDetailList.size());
  }

  @Test
  public void deleteRegistration() {
    String registrationId = UUID.randomUUID().toString();
    when(registrationDao.exists(registrationId)).thenReturn(true);
    registrationDetailService.delete(registrationId);
    verify(registrationDao, times(1)).deleteById(eq(registrationId));
    verify(registrationDao, times(1)).exists(eq(registrationId));
    verifyNoMoreInteractions(registrationDao);
  }

  @Test(expected = NotFoundException.class)
  public void deleteRegistrationException() {
    String registrationId = UUID.randomUUID().toString();
    when(registrationDao.exists(registrationId)).thenReturn(false);
    registrationDetailService.delete(registrationId);
  }

}

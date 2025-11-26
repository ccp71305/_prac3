package com.inttra.mercury.registration.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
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
  public void validateAndGet_TwoParameters_Success() {
    // Test the 2-parameter version without assigneeId
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, 1);
    assertNotNull(registrationDetail);
    assertEquals(registrationId, registrationDetail.getRegistrationId());
    assertEquals(Integer.valueOf(1), registrationDetail.getVersion());
    verify(registrationDao, times(1)).getRegistrationDetailByID(registrationId);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateAndGet_TwoParameters_NullVersion() {
    // Test null version validation in 2-parameter version
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    registrationDetailService.validateAndGet(registrationId, null);
  }

  @Test(expected = VersionMismatchException.class)
  public void validateAndGet_TwoParameters_VersionMismatch() {
    // Test version mismatch in 2-parameter version
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    // DB has version 1, but passing version 5
    registrationDetailService.validateAndGet(registrationId, 5);
  }

  @Test(expected = NotFoundException.class)
  public void validateAndGet_TwoParameters_NotFound() {
    // Test not found scenario in 2-parameter version
    String registrationId = "non-existent-id-99999";
    when(registrationDao.getRegistrationDetailByID(registrationId)).thenReturn(null);
    registrationDetailService.validateAndGet(registrationId, 1);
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
  public void supplementAndUpdate_ThreeParameters() {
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


  @Test(expected = VersionMismatchException.class)
  public void supplementAndUpdate_TwoParameters_VersionMismatch() {
    // Test version mismatch in 2-parameter version
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)  // Wrong version - DB has version 3
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    // Act - Should fail in validateAndGet step
    registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, inttraPrincipal);
  }

  @Test(expected = AssigneeMismatchException.class)
  public void supplementAndUpdate_TwoParameters_AssigneeMismatch() {
    // Test assignee mismatch in 2-parameter version
    InttraPrincipal differentUser = User.builder()
            .userId(999999)
            .companyId(1000)
            .firstName("Different")
            .surName("User")
            .build();

    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(3)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    // Act - Should fail because assignee doesn't match
    registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, differentUser);
  }

  @Test(expected = NotFoundException.class)
  public void supplementAndUpdate_TwoParameters_NotFound() {
    // Test registration not found in 2-parameter version
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String nonExistentId = "non-existent-id-12345";

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(nonExistentId)
            .version(1)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    when(registrationDao.getRegistrationDetailByID(nonExistentId)).thenReturn(null);

    // Act - Should fail in validateAndGet step
    registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, inttraPrincipal);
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

  @Test
  public void update_Success() {
    // Arrange
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    RegistrationDetail updatedDetail = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(2)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    when(registrationDao.getRegistrationDetailByID(registrationId)).thenReturn(updatedDetail);

    // Act
    RegistrationDetail result = registrationDetailService.update(registrationDetailToUpdate);

    // Assert
    assertNotNull(result);
    assertEquals(registrationId, result.getRegistrationId());
    assertEquals(Integer.valueOf(2), result.getVersion());
    verify(registrationDao, times(1)).update(registrationDetailToUpdate);
    verify(registrationDao, times(1)).getRegistrationDetailByID(registrationId);
    verifyNoMoreInteractions(registrationDao);
  }

  @Test(expected = IllegalArgumentException.class)
  public void update_NullRegistrationDetail() {
    // Act
    registrationDetailService.update(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void update_NullVersion() {
    // Arrange
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId("test-id-123")
            .version(null)
            .registrationStatus(RegistrationStatus.SUBMITTED)
            .build();

    // Act
    registrationDetailService.update(registrationDetailToUpdate);
  }

  @Test(expected = VersionMismatchException.class)
  public void update_ConditionalCheckFailed() {
    // Arrange
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    when(registrationDao.update(registrationDetailToUpdate))
            .thenThrow(ConditionalCheckFailedException.builder()
                    .message("The conditional request failed")
                    .build());

    // Act
    registrationDetailService.update(registrationDetailToUpdate);
  }

  @Test(expected = DynamoDbException.class)
  public void update_DynamoDbException() {
    // Arrange
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    when(registrationDao.update(registrationDetailToUpdate))
            .thenThrow(DynamoDbException.builder()
                    .message("DynamoDB service error")
                    .build());

    // Act
    registrationDetailService.update(registrationDetailToUpdate);
  }

  @Test(expected = RuntimeException.class)
  public void update_GenericException() {
    // Arrange
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)
            .registrationStatus(RegistrationStatus.OFAC_PASSED)
            .build();

    when(registrationDao.update(registrationDetailToUpdate))
            .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    registrationDetailService.update(registrationDetailToUpdate);
  }
// testcases for validateAndOverride
  @Test
  public void validateAndOverride_Success() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String registrationId = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";

    // This registration is already set up in @Before with version 3 and assignedToUserId "100320"
    // The inttraPrincipal userId is 100320, so it matches

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(3)  // Must match the DB version from assigned.json
            .companyName("Updated Company Name")
            .firstName("Updated First Name")
            .lastName("Updated Last Name")
            .logMessage("Registration Override - Company details updated")
            .build();

    // Mock save to return a version with incremented version number
    when(registrationDao.save(any(RegistrationDetail.class))).thenAnswer(invocation -> {
      RegistrationDetail saved = invocation.getArgument(0);
      saved.setVersion(4);  // Increment version after save
      return saved;
    });

    // Act
    RegistrationDetail result = registrationDetailService.validateAndOverride(registrationDetailToUpdate, inttraPrincipal);

    // Assert
    assertNotNull(result);
    assertEquals(registrationId, result.getRegistrationId());
    assertEquals(Integer.valueOf(3), result.getVersion());

    // Verify that supplementForOverride preserved values from DB
    assertNotNull(result.getAudit());
    assertNotNull(result.getAudit().getLastModifiedById());
    assertNotNull(result.getAudit().getLastModifiedDateUtc());

    verify(registrationDao, times(1)).save(any(RegistrationDetail.class));
    verify(registrationDao, times(2)).getRegistrationDetailByID(registrationId);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateAndOverride_NullLogMessage() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId("09403d2d-d813-4aaf-9a8d-c3caa3845a63")
            .version(3)
            .logMessage(null)
            .build();

    // Act
    registrationDetailService.validateAndOverride(registrationDetailToUpdate, inttraPrincipal);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateAndOverride_EmptyLogMessage() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId("09403d2d-d813-4aaf-9a8d-c3caa3845a63")
            .version(3)
            .logMessage("")
            .build();

    // Act
    registrationDetailService.validateAndOverride(registrationDetailToUpdate, inttraPrincipal);
  }

  @Test(expected = VersionMismatchException.class)
  public void validateAndOverride_VersionMismatch() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId("09403d2d-d813-4aaf-9a8d-c3caa3845a63")
            .version(1)  // Wrong version - DB has version 3
            .logMessage("Registration Override")
            .build();

    // Act
    registrationDetailService.validateAndOverride(registrationDetailToUpdate, inttraPrincipal);
  }

  @Test(expected = AssigneeMismatchException.class)
  public void validateAndOverride_AssigneeMismatch() {
    // Arrange
    InttraPrincipal differentUser = User.builder()
            .userId(999999)
            .companyId(1000)
            .firstName("Different")
            .surName("User")
            .build();

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId("09403d2d-d813-4aaf-9a8d-c3caa3845a63")
            .version(3)
            .logMessage("Registration Override")
            .build();

    // Act - Should fail because assignee doesn't match
    registrationDetailService.validateAndOverride(registrationDetailToUpdate, differentUser);
  }

  @Test(expected = NotFoundException.class)
  public void validateAndOverride_RegistrationNotFound() {
    // Arrange
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String nonExistentId = "non-existent-id-12345";

    RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
            .registrationId(nonExistentId)
            .version(1)
            .logMessage("Registration Override")
            .build();

    when(registrationDao.getRegistrationDetailByID(nonExistentId)).thenReturn(null);

    // Act
    registrationDetailService.validateAndOverride(registrationDetailToUpdate, inttraPrincipal);
  }

  @Test
  public void findAll_Success() {
    // Arrange
    String registrationId1 = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    String registrationId2 = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    String registrationId3 = "test-id-12345";

    List<RegistrationDetail> keys = Arrays.asList(
            RegistrationDetail.builder().registrationId(registrationId1).build(),
            RegistrationDetail.builder().registrationId(registrationId2).build(),
            RegistrationDetail.builder().registrationId(registrationId3).build()
    );

    RegistrationDetail detail1 = RegistrationDetail.builder()
            .registrationId(registrationId1)
            .version(1)
            .companyName("Company 1")
            .build();

    RegistrationDetail detail2 = RegistrationDetail.builder()
            .registrationId(registrationId2)
            .version(3)
            .companyName("Company 2")
            .build();

    RegistrationDetail detail3 = RegistrationDetail.builder()
            .registrationId(registrationId3)
            .version(1)
            .companyName("Company 3")
            .build();

    List<RegistrationDetail> expectedResults = Arrays.asList(detail1, detail2, detail3);
    List<String> expectedIds = Arrays.asList(registrationId1, registrationId2, registrationId3);

    when(registrationDao.findAll(expectedIds)).thenReturn(expectedResults);

    // Act
    List<RegistrationDetail> result = registrationDetailService.findAll(keys);

    // Assert
    assertNotNull(result);
    assertEquals(3, result.size());
    assertEquals(registrationId1, result.get(0).getRegistrationId());
    assertEquals(registrationId2, result.get(1).getRegistrationId());
    assertEquals(registrationId3, result.get(2).getRegistrationId());

    verify(registrationDao, times(1)).findAll(expectedIds);
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void findAll_EmptyList() {
    // Arrange
    List<RegistrationDetail> keys = Arrays.asList();
    List<String> expectedIds = Arrays.asList();

    when(registrationDao.findAll(expectedIds)).thenReturn(Arrays.asList());

    // Act
    List<RegistrationDetail> result = registrationDetailService.findAll(keys);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.size());

    verify(registrationDao, times(1)).findAll(expectedIds);
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void findAll_SingleItem() {
    // Arrange
    String registrationId = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";

    List<RegistrationDetail> keys = Arrays.asList(
            RegistrationDetail.builder().registrationId(registrationId).build()
    );

    RegistrationDetail detail = RegistrationDetail.builder()
            .registrationId(registrationId)
            .version(1)
            .companyName("Test Company")
            .build();

    List<String> expectedIds = Arrays.asList(registrationId);

    when(registrationDao.findAll(expectedIds)).thenReturn(Arrays.asList(detail));

    // Act
    List<RegistrationDetail> result = registrationDetailService.findAll(keys);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(registrationId, result.get(0).getRegistrationId());
    assertEquals("Test Company", result.get(0).getCompanyName());

    verify(registrationDao, times(1)).findAll(expectedIds);
    verifyNoMoreInteractions(registrationDao);
  }

  @Test
  public void findAll_PartialResults() {
    // Arrange - Request 3 IDs but only 2 exist in DB
    String registrationId1 = "bb8e695a-0e94-4d55-8b39-bc4f6eb63831";
    String registrationId2 = "09403d2d-d813-4aaf-9a8d-c3caa3845a63";
    String registrationId3 = "non-existent-id";

    List<RegistrationDetail> keys = Arrays.asList(
            RegistrationDetail.builder().registrationId(registrationId1).build(),
            RegistrationDetail.builder().registrationId(registrationId2).build(),
            RegistrationDetail.builder().registrationId(registrationId3).build()
    );

    RegistrationDetail detail1 = RegistrationDetail.builder()
            .registrationId(registrationId1)
            .version(1)
            .build();

    RegistrationDetail detail2 = RegistrationDetail.builder()
            .registrationId(registrationId2)
            .version(3)
            .build();

    // Only return 2 results (3rd ID not found)
    List<RegistrationDetail> expectedResults = Arrays.asList(detail1, detail2);
    List<String> expectedIds = Arrays.asList(registrationId1, registrationId2, registrationId3);

    when(registrationDao.findAll(expectedIds)).thenReturn(expectedResults);

    // Act
    List<RegistrationDetail> result = registrationDetailService.findAll(keys);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.size());

    verify(registrationDao, times(1)).findAll(expectedIds);
    verifyNoMoreInteractions(registrationDao);
  }

}

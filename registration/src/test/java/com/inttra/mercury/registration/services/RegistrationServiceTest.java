package com.inttra.mercury.registration.services;

import com.amazonaws.services.dynamodbv2.model.AmazonDynamoDBException;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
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

  @Before
  public void setUp() throws Exception {
    registrationDao = mock(RegistrationDao.class);
    executorService = mock(ExecutorService.class);

    registrationService = new RegistrationService(registrationDao, executorService);
    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());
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
    Assert.assertEquals(RegistrationStatus.SUBMITTED, response.getStatus());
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
}

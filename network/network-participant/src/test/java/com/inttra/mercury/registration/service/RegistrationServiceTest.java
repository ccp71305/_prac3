package com.inttra.mercury.registration.service;

import com.inttra.mercury.registration.model.RegistrationInfo;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.mercury.RegistrationDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.BadRequestException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RegistrationServiceTest {

  private RegistrationService registrationService;
  private InttraCompanyDao inttraCompanyDao;
  private RegistrationDao registrationDao;

  @Before
  public void setUp() throws Exception {
      inttraCompanyDao = mock(InttraCompanyDao.class);
      registrationDao = mock(RegistrationDao.class);
      registrationService = new RegistrationService(inttraCompanyDao, registrationDao);
  }

  @Test
  public void persistRegistrationInfo() {
      Long nextInttraCompanyId = (long) Math.random();
      when(inttraCompanyDao.getNextInttraCompanyId()).thenReturn(nextInttraCompanyId);

      RegistrationInfo regInfo = RegistrationInfo.builder()
              .registrationId(UUID.randomUUID().toString()).userId("testuser@inttra.com").build();
      RegistrationInfo resultInfo = registrationService.persistRegistrationInfo(regInfo);

      Assert.assertNotNull(regInfo);
      Assert.assertEquals(resultInfo.getRegistrationId(), regInfo.getRegistrationId());
      Assert.assertEquals(resultInfo.getUserId(), regInfo.getUserId());
      Assert.assertEquals(resultInfo.getInttraCompanyid(), nextInttraCompanyId);

      verify(registrationDao, times(1)).registrationIdExists(anyString());
      verify(registrationDao, times(1)).insertRegistrationDetails(regInfo);
      verify(inttraCompanyDao, times(1)).getNextInttraCompanyId();
      verifyNoMoreInteractions(registrationDao, inttraCompanyDao);
  }

  @Test(expected = BadRequestException.class)
  public void persistRegistrationInfo_Exception() {
    registrationService.persistRegistrationInfo(RegistrationInfo.builder().build());
  }

    @Test(expected = BadRequestException.class)
    public void persistRegistrationInfo_Duplicate() {
        when(registrationDao.registrationIdExists("TEST_REG_ID")).thenReturn(true);
        registrationService.persistRegistrationInfo(RegistrationInfo.builder().registrationId("TEST_REG_ID").userId("TEST_USER_ID").build());
    }

  @Test
  public void getInttraCompanyId() {
      String registrationId = UUID.randomUUID().toString();
      Long inttraCompanyId = (long) Math.random();
      when(registrationDao.getInttraCompanyId(registrationId)).thenReturn(inttraCompanyId);

      Long responseInttraCompanyId = registrationService.getInttraCompanyId(registrationId);
      Assert.assertEquals(inttraCompanyId, responseInttraCompanyId);
  }

  @Test
  public void inputvalidate() {
      RegistrationInfo input = null;
      BadRequestExceptionHandler(input);  // Null Input

      input = RegistrationInfo.builder().build();
      BadRequestExceptionHandler(input); // Null fields

      input = RegistrationInfo.builder().registrationId("").userId("").build();
      BadRequestExceptionHandler(input); // Empty fields

      input = RegistrationInfo.builder().registrationId("   ").userId("   ").build();
      BadRequestExceptionHandler(input); // White Spaces
  }


  private void BadRequestExceptionHandler(RegistrationInfo registrationInfo) {

      boolean exceptionFound = false;
      try {
          registrationService.persistRegistrationInfo(registrationInfo);
      }
      catch (BadRequestException bae) {
         exceptionFound = true;
      }

      Assert.assertTrue(exceptionFound);
  }
}

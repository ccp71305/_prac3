package com.inttra.mercury.registration.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.registration.services.RegistrationService;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RegistrationResourceTest {

  private RegistrationService registrationService;
  private RegistrationResource registrationResource;
  private SecurityContext securityContext;


  @Before
  public void setUp() {
    registrationService = mock(RegistrationService.class);
    registrationResource = new RegistrationResource(registrationService);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());
  }


  @Test
  public void fetchRegistrations_All() {
    registrationResource.fetchRegistrations(securityContext, "all");
    registrationResource.fetchRegistrations(securityContext, "ALL");
    verify(registrationService, times(2)).getAllRegistrationRecords();
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  public void fetchRegistrations_Open() {
    registrationResource.fetchRegistrations(securityContext, "open");
    registrationResource.fetchRegistrations(securityContext, "OPEN");
    verify(registrationService, times(2)).getAllOpenedRegistrationRecords();
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  public void fetchRegistrations_Assigned() {
    registrationResource.fetchRegistrations(securityContext, "assigned");
    registrationResource.fetchRegistrations(securityContext, "ASSIGNED");
    verify(registrationService, times(2)).getAllAssignedToUserRegistrationRecords("100320");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  public void fetchRegistrations_UnAssigned() {
    registrationResource.fetchRegistrations(securityContext, "unassigned");
    registrationResource.fetchRegistrations(securityContext, "UNASSIGNED");
    verify(registrationService, times(2)).getAllUnassignedRegistrationRecords();
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  public void fetchRegistrations_Terminal() {
    registrationResource.fetchRegistrations(securityContext, "terminal");
    registrationResource.fetchRegistrations(securityContext, "TERMINAL");
    verify(registrationService, times(2)).getAllRegistrationStatusWithTerminalStatus();
    verifyNoMoreInteractions(registrationService);
  }

  @Test(expected = IllegalArgumentException.class)
  public void fetchRegistrations_Unknown() {
    registrationResource.fetchRegistrations(securityContext, "test");
  }
}

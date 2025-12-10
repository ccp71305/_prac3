package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.persistence.userData.model.UserPreference;
import com.inttra.mercury.oceanschedules.service.UserPreferenceService;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserPreferenceResourceTest {

    @Mock
    private UserPreferenceService userPreferenceService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private User user;

    private UserPreferenceResource userPreferenceResource;

    @BeforeEach
    void setUp() {
        userPreferenceResource = new UserPreferenceResource(userPreferenceService);
    }

    @Test
    void testGet_WithPreference_ReturnsOk() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = createSampleUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(userPreferenceService.getUserPreference(userId)).thenReturn(Optional.of(userPreference));

        Response response = userPreferenceResource.get(securityContext);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertEquals(userPreference, response.getEntity());
        verify(userPreferenceService).getUserPreference(userId);
    }

    @Test
    void testGet_WithoutPreference_ReturnsNoContent() throws IOException {
        Integer userId = 12345;

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(userPreferenceService.getUserPreference(userId)).thenReturn(Optional.empty());

        Response response = userPreferenceResource.get(securityContext);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(userPreferenceService).getUserPreference(userId);
    }

    @Test
    void testGet_ThrowsIOException_ThrowsMercuryOSServiceException() throws IOException {
        Integer userId = 12345;

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(userPreferenceService.getUserPreference(userId)).thenThrow(new IOException("Test IO Exception"));

        assertThrows(MercuryOSServiceException.class, () -> userPreferenceResource.get(securityContext));
        verify(userPreferenceService).getUserPreference(userId);
    }

    @Test
    void testGet_VerifiesSecurityContext() throws IOException {
        Integer userId = 12345;

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(userPreferenceService.getUserPreference(userId)).thenReturn(Optional.empty());

        userPreferenceResource.get(securityContext);

        verify(securityContext).getUserPrincipal();
        verify(user).getUserId();
    }

    @Test
    void testSave_Success_ReturnsNoContent() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = createSampleUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(userPreferenceService).saveUserPreference(userPreference, userId);

        Response response = userPreferenceResource.save(securityContext, userPreference);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(userPreferenceService).saveUserPreference(userPreference, userId);
    }

    @Test
    void testSave_ThrowsIOException_ThrowsMercuryOSServiceException() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = createSampleUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doThrow(new IOException("Test IO Exception"))
                .when(userPreferenceService).saveUserPreference(userPreference, userId);

        assertThrows(MercuryOSServiceException.class,
                () -> userPreferenceResource.save(securityContext, userPreference));
        verify(userPreferenceService).saveUserPreference(userPreference, userId);
    }

    @Test
    void testSave_VerifiesSecurityContext() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = createSampleUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(userPreferenceService).saveUserPreference(userPreference, userId);

        userPreferenceResource.save(securityContext, userPreference);

        verify(securityContext).getUserPrincipal();
        verify(user).getUserId();
    }

    @Test
    void testSave_WithNullCarrierPreferences_Success() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = new UserPreference();
        userPreference.setDefaultWeeksOut(4);
        userPreference.setCarrierPreferences(null);

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(userPreferenceService).saveUserPreference(userPreference, userId);

        Response response = userPreferenceResource.save(securityContext, userPreference);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(userPreferenceService).saveUserPreference(userPreference, userId);
    }

    @Test
    void testSave_WithCompletePreferences_Success() throws IOException {
        Integer userId = 12345;
        UserPreference userPreference = createCompleteUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(userPreferenceService).saveUserPreference(userPreference, userId);

        Response response = userPreferenceResource.save(securityContext, userPreference);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(userPreferenceService).saveUserPreference(userPreference, userId);
    }

    @Test
    void testGet_MultipleUsers_ReturnsCorrectPreferences() throws IOException {
        Integer userId1 = 11111;
        Integer userId2 = 22222;
        UserPreference preference1 = createSampleUserPreference();
        UserPreference preference2 = new UserPreference();
        preference2.setDefaultWeeksOut(8);

        when(securityContext.getUserPrincipal()).thenReturn(user);

        // First user
        when(user.getUserId()).thenReturn(userId1);
        when(userPreferenceService.getUserPreference(userId1)).thenReturn(Optional.of(preference1));
        Response response1 = userPreferenceResource.get(securityContext);
        assertEquals(Response.Status.OK.getStatusCode(), response1.getStatus());
        assertEquals(preference1, response1.getEntity());

        // Second user
        when(user.getUserId()).thenReturn(userId2);
        when(userPreferenceService.getUserPreference(userId2)).thenReturn(Optional.of(preference2));
        Response response2 = userPreferenceResource.get(securityContext);
        assertEquals(Response.Status.OK.getStatusCode(), response2.getStatus());
        assertEquals(preference2, response2.getEntity());

        verify(userPreferenceService).getUserPreference(userId1);
        verify(userPreferenceService).getUserPreference(userId2);
    }

    @Test
    void testSave_CalledMultipleTimes_AllSucceed() throws IOException {
        Integer userId = 12345;
        UserPreference preference1 = createSampleUserPreference();
        UserPreference preference2 = createCompleteUserPreference();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(userPreferenceService).saveUserPreference(any(UserPreference.class), eq(userId));

        Response response1 = userPreferenceResource.save(securityContext, preference1);
        Response response2 = userPreferenceResource.save(securityContext, preference2);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response1.getStatus());
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response2.getStatus());
        verify(userPreferenceService, times(2)).saveUserPreference(any(UserPreference.class), eq(userId));
    }

    private UserPreference createSampleUserPreference() {
        UserPreference preference = new UserPreference();
        preference.setDefaultWeeksOut(4);
        preference.setDefaultDateType(SearchDateType.ByDepartureDate);
        preference.setIncludeNearbyOriginPorts(true);
        preference.setIncludeNearbyDestinationPorts(false);

        UserPreference.CarrierPreferences carrierPrefs = new UserPreference.CarrierPreferences();
        carrierPrefs.setScacs(Arrays.asList("MAEU", "MSCU"));
        preference.setCarrierPreferences(carrierPrefs);

        return preference;
    }

    private UserPreference createCompleteUserPreference() {
        UserPreference preference = new UserPreference();
        preference.setDefaultWeeksOut(6);
        preference.setDefaultDateType(SearchDateType.ByArrivalDate);
        preference.setIncludeNearbyOriginPorts(false);
        preference.setIncludeNearbyDestinationPorts(true);

        UserPreference.CarrierPreferences carrierPrefs = new UserPreference.CarrierPreferences();
        carrierPrefs.setScacs(Arrays.asList("COSU", "HLCU", "OOLU"));
        preference.setCarrierPreferences(carrierPrefs);

        UserPreference.DaysOfWeekPreferences daysPrefs = new UserPreference.DaysOfWeekPreferences();
        UserPreference.PreferenceDays departureDays = new UserPreference.PreferenceDays();
        departureDays.setMondays(true);
        departureDays.setTuesdays(true);
        departureDays.setWednesdays(true);
        departureDays.setThursdays(true);
        departureDays.setFridays(true);
        daysPrefs.setDepartureDays(departureDays);
        preference.setDaysOfWeekPreferences(daysPrefs);

        return preference;
    }
}

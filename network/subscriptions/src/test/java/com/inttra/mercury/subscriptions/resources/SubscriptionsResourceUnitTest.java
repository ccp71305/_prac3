package com.inttra.mercury.subscriptions.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.GroupedPreference;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Preference;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionsResource - Unit Tests")
class SubscriptionsResourceUnitTest {

    @Mock
    private SubscriptionsService subscriptionsService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private SubscriptionsResource subscriptionsResource;

    private InttraPrincipal principal;
    private Subscription testSubscription;

    @BeforeEach
    void setUp() {
        principal = new InttraPrincipal();
        principal.setCompanyId(100);
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        
        testSubscription = createTestSubscription("test-hash-key", ModuleType.Booking, 100);
    }

    // Constructor Tests
    
    @Test
    @DisplayName("Constructor - with valid service - should create instance")
    void constructor_withValidService_shouldCreateInstance() {
        SubscriptionsResource resource = new SubscriptionsResource(subscriptionsService);
        
        assertNotNull(resource);
    }

    // createOrUpdate Tests
    
    @Test
    @DisplayName("createOrUpdate - with valid subscription - should create or update")
    void createOrUpdate_withValidSubscription_shouldCreateOrUpdate() throws IllegalAccessException {
        Subscription inputSubscription = createTestSubscription("hash1", ModuleType.Booking, 100);
        when(subscriptionsService.createOrUpdate(any(InttraPrincipal.class), any(Subscription.class)))
                .thenReturn(inputSubscription);
        
        Subscription result = subscriptionsResource.createOrUpdate(securityContext, inputSubscription);
        
        assertNotNull(result);
        assertEquals("hash1", result.getHashKey());
        verify(subscriptionsService, times(1)).createOrUpdate(eq(principal), eq(inputSubscription));
    }

    @Test
    @DisplayName("createOrUpdate - with null companyId and blank ediId and ftpId - should throw WebApplicationException")
    void createOrUpdate_withNullCompanyIdAndBlankEdiIdAndFtpId_shouldThrowWebApplicationException() {
        Subscription invalidSubscription = createTestSubscription("hash1", ModuleType.Booking, null);
        invalidSubscription.setEdiId("");
        invalidSubscription.setFtpId("");
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.createOrUpdate(securityContext, invalidSubscription)
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Either InttraCompanyId or EDI ID or FTP ID is mandatory"));
    }

    @Test
    @DisplayName("createOrUpdate - with zero companyId and blank ediId and ftpId - should throw WebApplicationException")
    void createOrUpdate_withZeroCompanyIdAndBlankEdiIdAndFtpId_shouldThrowWebApplicationException() {
        Subscription invalidSubscription = createTestSubscription("hash1", ModuleType.Booking, 0);
        invalidSubscription.setEdiId("");
        invalidSubscription.setFtpId("");
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.createOrUpdate(securityContext, invalidSubscription)
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("createOrUpdate - with null companyId but valid ediId - should succeed")
    void createOrUpdate_withNullCompanyIdButValidEdiId_shouldSucceed() throws IllegalAccessException {
        Subscription subscription = createTestSubscription("hash1", ModuleType.Booking, null);
        subscription.setEdiId("EDI123");
        subscription.setFtpId("");
        when(subscriptionsService.createOrUpdate(any(InttraPrincipal.class), any(Subscription.class)))
                .thenReturn(subscription);
        
        Subscription result = subscriptionsResource.createOrUpdate(securityContext, subscription);
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).createOrUpdate(any(InttraPrincipal.class), any(Subscription.class));
    }

    @Test
    @DisplayName("createOrUpdate - with null companyId but valid ftpId - should succeed")
    void createOrUpdate_withNullCompanyIdButValidFtpId_shouldSucceed() throws IllegalAccessException {
        Subscription subscription = createTestSubscription("hash1", ModuleType.Booking, null);
        subscription.setEdiId("");
        subscription.setFtpId("FTP123");
        when(subscriptionsService.createOrUpdate(any(InttraPrincipal.class), any(Subscription.class)))
                .thenReturn(subscription);
        
        Subscription result = subscriptionsResource.createOrUpdate(securityContext, subscription);
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).createOrUpdate(any(InttraPrincipal.class), any(Subscription.class));
    }

    // updateStatus Tests
    
    @Test
    @DisplayName("updateStatus - with valid hashKey and true flag - should update status")
    void updateStatus_withValidHashKeyAndTrueFlag_shouldUpdateStatus() throws IllegalAccessException {
        when(subscriptionsService.updateActiveFlag(any(InttraPrincipal.class), anyString(), anyBoolean()))
                .thenReturn(testSubscription);
        
        Subscription result = subscriptionsResource.updateStatus(securityContext, "hash1", "true");
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).updateActiveFlag(eq(principal), eq("hash1"), eq(true));
    }

    @Test
    @DisplayName("updateStatus - with valid hashKey and false flag - should update status")
    void updateStatus_withValidHashKeyAndFalseFlag_shouldUpdateStatus() throws IllegalAccessException {
        when(subscriptionsService.updateActiveFlag(any(InttraPrincipal.class), anyString(), anyBoolean()))
                .thenReturn(testSubscription);
        
        Subscription result = subscriptionsResource.updateStatus(securityContext, "hash1", "false");
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).updateActiveFlag(eq(principal), eq("hash1"), eq(false));
    }

    @Test
    @DisplayName("updateStatus - when service throws IllegalArgumentException - should throw NotFoundException")
    void updateStatus_whenServiceThrowsIllegalArgumentException_shouldThrowNotFoundException() throws IllegalAccessException {
        when(subscriptionsService.updateActiveFlag(any(InttraPrincipal.class), anyString(), anyBoolean()))
                .thenThrow(new IllegalArgumentException("Subscription not found"));
        
        assertThrows(NotFoundException.class, () -> 
            subscriptionsResource.updateStatus(securityContext, "invalid-hash", "true")
        );
    }

    // getModuleSubscriptions Tests
    
    @Test
    @DisplayName("getModuleSubscriptions - with valid module - should return subscriptions")
    void getModuleSubscriptions_withValidModule_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Arrays.asList(
            createTestSubscription("hash1", ModuleType.Booking, 100),
            createTestSubscription("hash2", ModuleType.Booking, 200)
        );
        when(subscriptionsService.findAllSubscriptions(any(ModuleType.class)))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getModuleSubscriptions("Booking");
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(subscriptionsService, times(1)).findAllSubscriptions(eq(ModuleType.Booking));
    }

    @Test
    @DisplayName("getModuleSubscriptions - with ShippingInstruction module - should return subscriptions")
    void getModuleSubscriptions_withShippingInstructionModule_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Collections.singletonList(
            createTestSubscription("hash1", ModuleType.ShippingInstruction, 100)
        );
        when(subscriptionsService.findAllSubscriptions(any(ModuleType.class)))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getModuleSubscriptions("ShippingInstruction");
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsService, times(1)).findAllSubscriptions(eq(ModuleType.ShippingInstruction));
    }

    // getSubscriptionCustomizationConfiguration Tests
    
    @Test
    @DisplayName("getSubscriptionCustomizationConfiguration - with all params - should return configurations")
    void getSubscriptionCustomizationConfiguration_withAllParams_shouldReturnConfigurations() {
        List<CustomizationConfiguration> configs = Arrays.asList(
            new CustomizationConfiguration(),
            new CustomizationConfiguration()
        );
        when(subscriptionsService.findCustomizations(anyString(), anyString(), anyString()))
                .thenReturn(configs);
        
        List<CustomizationConfiguration> result = subscriptionsResource
                .getSubscriptionCustomizationConfiguration("typeA", "Booking", "contextA");
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(subscriptionsService, times(1))
                .findCustomizations(eq("typeA"), eq("Booking"), eq("contextA"));
    }

    @Test
    @DisplayName("getSubscriptionCustomizationConfiguration - with null subscriptionType - should call service")
    void getSubscriptionCustomizationConfiguration_withNullSubscriptionType_shouldCallService() {
        when(subscriptionsService.findCustomizations(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        
        List<CustomizationConfiguration> result = subscriptionsResource
                .getSubscriptionCustomizationConfiguration(null, "Booking", "contextA");
        
        assertNotNull(result);
        verify(subscriptionsService, times(1))
                .findCustomizations(eq(null), eq("Booking"), eq("contextA"));
    }

    // getSubscription Tests
    
    @Test
    @DisplayName("getSubscription - with valid params and includeInactive true - should return subscriptions")
    void getSubscription_withValidParamsAndIncludeInactiveTrue_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Arrays.asList(
            createTestSubscription("hash1", ModuleType.Booking, 100),
            createTestSubscription("hash2", ModuleType.Booking, 100)
        );
        when(subscriptionsService.findSubscription(anyInt(), any(ModuleType.class), anyBoolean()))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getSubscription("Booking", 100, true);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(subscriptionsService, times(1))
                .findSubscription(eq(100), eq(ModuleType.Booking), eq(true));
    }

    @Test
    @DisplayName("getSubscription - with valid params and includeInactive false - should return subscriptions")
    void getSubscription_withValidParamsAndIncludeInactiveFalse_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Collections.singletonList(
            createTestSubscription("hash1", ModuleType.Booking, 100)
        );
        when(subscriptionsService.findSubscription(anyInt(), any(ModuleType.class), anyBoolean()))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getSubscription("Booking", 100, false);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsService, times(1))
                .findSubscription(eq(100), eq(ModuleType.Booking), eq(false));
    }

    @Test
    @DisplayName("getSubscription - with null includeInactive - should default to false")
    void getSubscription_withNullIncludeInactive_shouldDefaultToFalse() {
        when(subscriptionsService.findSubscription(anyInt(), any(ModuleType.class), anyBoolean()))
                .thenReturn(Collections.emptyList());
        
        List<Subscription> result = subscriptionsResource.getSubscription("Booking", 100, null);
        
        assertNotNull(result);
        verify(subscriptionsService, times(1))
                .findSubscription(eq(100), eq(ModuleType.Booking), eq(false));
    }

    // getSubscriptionByEdiId Tests
    
    @Test
    @DisplayName("getSubscriptionByEdiId - with valid ediId - should return subscriptions")
    void getSubscriptionByEdiId_withValidEdiId_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Collections.singletonList(
            createTestSubscription("hash1", ModuleType.Booking, 100)
        );
        when(subscriptionsService.findSubscription(anyString(), any(ModuleType.class), anyBoolean()))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getSubscriptionByEdiId("Booking", "EDI123", true);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsService, times(1))
                .findSubscription(eq("EDI123"), eq(ModuleType.Booking), eq(true));
    }

    @Test
    @DisplayName("getSubscriptionByEdiId - with null includeInactive - should default to false")
    void getSubscriptionByEdiId_withNullIncludeInactive_shouldDefaultToFalse() {
        when(subscriptionsService.findSubscription(anyString(), any(ModuleType.class), anyBoolean()))
                .thenReturn(Collections.emptyList());
        
        List<Subscription> result = subscriptionsResource.getSubscriptionByEdiId("Booking", "EDI123", null);
        
        assertNotNull(result);
        verify(subscriptionsService, times(1))
                .findSubscription(eq("EDI123"), eq(ModuleType.Booking), eq(false));
    }

    // getSubscriptionByFtpId Tests
    
    @Test
    @DisplayName("getSubscriptionByFtpId - with valid ftpId - should return subscriptions")
    void getSubscriptionByFtpId_withValidFtpId_shouldReturnSubscriptions() {
        List<Subscription> subscriptions = Collections.singletonList(
            createTestSubscription("hash1", ModuleType.Booking, 100)
        );
        when(subscriptionsService.findSubscriptionbyFtpId(anyString(), any(ModuleType.class), anyBoolean()))
                .thenReturn(subscriptions);
        
        List<Subscription> result = subscriptionsResource.getSubscriptionByFtpId("Booking", "FTP123", true);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsService, times(1))
                .findSubscriptionbyFtpId(eq("FTP123"), eq(ModuleType.Booking), eq(true));
    }

    @Test
    @DisplayName("getSubscriptionByFtpId - with null includeInactive - should default to false")
    void getSubscriptionByFtpId_withNullIncludeInactive_shouldDefaultToFalse() {
        when(subscriptionsService.findSubscriptionbyFtpId(anyString(), any(ModuleType.class), anyBoolean()))
                .thenReturn(Collections.emptyList());
        
        List<Subscription> result = subscriptionsResource.getSubscriptionByFtpId("Booking", "FTP123", null);
        
        assertNotNull(result);
        verify(subscriptionsService, times(1))
                .findSubscriptionbyFtpId(eq("FTP123"), eq(ModuleType.Booking), eq(false));
    }

    // deleteSubscription Tests
    
    @Test
    @DisplayName("deleteSubscription - with valid hashKey - should delete")
    void deleteSubscription_withValidHashKey_shouldDelete() throws IllegalAccessException {
        assertDoesNotThrow(() -> 
            subscriptionsResource.deleteSubscription(securityContext, "hash1")
        );
        
        verify(subscriptionsService, times(1)).deleteSubscriptionById(eq(principal), eq("hash1"));
    }

    @Test
    @DisplayName("deleteSubscription - when service throws IllegalArgumentException - should throw NotFoundException")
    void deleteSubscription_whenServiceThrowsIllegalArgumentException_shouldThrowNotFoundException() throws IllegalAccessException {
        doThrow(new IllegalArgumentException("Subscription not found"))
                .when(subscriptionsService).deleteSubscriptionById(any(InttraPrincipal.class), anyString());
        
        assertThrows(NotFoundException.class, () -> 
            subscriptionsResource.deleteSubscription(securityContext, "invalid-hash")
        );
    }

    // findByHashKey Tests
    
    @Test
    @DisplayName("findByHashKey - with existing hashKey - should return subscription")
    void findByHashKey_withExistingHashKey_shouldReturnSubscription() {
        when(subscriptionsService.findByHashKey(anyString()))
                .thenReturn(Optional.of(testSubscription));
        
        Subscription result = subscriptionsResource.findByHashKey("hash1");
        
        assertNotNull(result);
        assertEquals("test-hash-key", result.getHashKey());
        verify(subscriptionsService, times(1)).findByHashKey(eq("hash1"));
    }

    @Test
    @DisplayName("findByHashKey - with non-existing hashKey - should throw NotFoundException")
    void findByHashKey_withNonExistingHashKey_shouldThrowNotFoundException() {
        when(subscriptionsService.findByHashKey(anyString()))
                .thenReturn(Optional.empty());
        
        assertThrows(NotFoundException.class, () -> 
            subscriptionsResource.findByHashKey("non-existing-hash")
        );
    }

    // searchSubscriptions Tests
    
    @Test
    @DisplayName("searchSubscriptions - with valid inttraCompanyId - should return results")
    void searchSubscriptions_withValidInttraCompanyId_shouldReturnResults() {
        Subscriptions subscriptions = new Subscriptions();
        subscriptions.setResults(Arrays.asList(testSubscription));
        subscriptions.setTotal(1);
        when(subscriptionsService.searchSubscriptions(any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        
        Subscriptions result = subscriptionsResource.searchSubscriptions(
            ModuleType.Booking, 100, false, null, null, null, 10000, 0, null, null
        );
        
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(subscriptionsService, times(1)).searchSubscriptions(any(SubscriptionSearchAttributes.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with valid globalId - should return results")
    void searchSubscriptions_withValidGlobalId_shouldReturnResults() {
        Subscriptions subscriptions = new Subscriptions();
        subscriptions.setResults(Collections.emptyList());
        subscriptions.setTotal(0);
        when(subscriptionsService.searchSubscriptions(any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        
        Subscriptions result = subscriptionsResource.searchSubscriptions(
            ModuleType.Booking, null, false, 500, null, null, 10000, 0, null, null
        );
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).searchSubscriptions(any(SubscriptionSearchAttributes.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with valid ftpId - should return results")
    void searchSubscriptions_withValidFtpId_shouldReturnResults() {
        Subscriptions subscriptions = new Subscriptions();
        subscriptions.setResults(Collections.emptyList());
        when(subscriptionsService.searchSubscriptions(any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        
        Subscriptions result = subscriptionsResource.searchSubscriptions(
            ModuleType.Booking, null, false, null, "FTP123", null, 10000, 0, null, null
        );
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).searchSubscriptions(any(SubscriptionSearchAttributes.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with valid ediId - should return results")
    void searchSubscriptions_withValidEdiId_shouldReturnResults() {
        Subscriptions subscriptions = new Subscriptions();
        subscriptions.setResults(Collections.emptyList());
        when(subscriptionsService.searchSubscriptions(any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        
        Subscriptions result = subscriptionsResource.searchSubscriptions(
            ModuleType.Booking, null, false, null, null, "EDI123", 10000, 0, null, null
        );
        
        assertNotNull(result);
        verify(subscriptionsService, times(1)).searchSubscriptions(any(SubscriptionSearchAttributes.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with all search params null or empty - should throw WebApplicationException")
    void searchSubscriptions_withAllSearchParamsNullOrEmpty_shouldThrowWebApplicationException() {
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.searchSubscriptions(
                ModuleType.Booking, null, false, null, null, null, 10000, 0, null, null
            )
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("searchSubscriptions - with zero inttraCompanyId - should throw WebApplicationException")
    void searchSubscriptions_withZeroInttraCompanyId_shouldThrowWebApplicationException() {
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.searchSubscriptions(
                ModuleType.Booking, 0, false, null, null, null, 10000, 0, null, null
            )
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("searchSubscriptions - with custom limit and offset - should pass to service")
    void searchSubscriptions_withCustomLimitAndOffset_shouldPassToService() {
        Subscriptions subscriptions = new Subscriptions();
        subscriptions.setResults(Collections.emptyList());
        when(subscriptionsService.searchSubscriptions(any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        
        ArgumentCaptor<SubscriptionSearchAttributes> captor = ArgumentCaptor.forClass(SubscriptionSearchAttributes.class);
        
        subscriptionsResource.searchSubscriptions(
            ModuleType.Booking, 100, true, null, null, null, 500, 50, "name", "ASC"
        );
        
        verify(subscriptionsService).searchSubscriptions(captor.capture());
        SubscriptionSearchAttributes captured = captor.getValue();
        assertEquals(500, captured.getLimit());
        assertEquals(50, captured.getOffset());
        assertEquals("name", captured.getSortField());
        assertEquals("ASC", captured.getSortOrder());
    }

    // exportSubscription Tests
    
    @Test
    @DisplayName("exportSubscription - with valid inttraCompanyId - should return response with excel")
    void exportSubscription_withValidInttraCompanyId_shouldReturnResponseWithExcel() {
        Response response = subscriptionsResource.exportSubscription(
            ModuleType.Booking, 100, false, null, null, null
        );
        
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getHeaderString("Content-Type").contains("application/vnd.ms-excel"));
        assertTrue(response.getHeaderString("Content-Disposition").contains("attachment"));
        assertTrue(response.getHeaderString("Content-Disposition").contains("SubscriptionExport-"));
    }

    @Test
    @DisplayName("exportSubscription - with valid globalId - should return response with excel")
    void exportSubscription_withValidGlobalId_shouldReturnResponseWithExcel() {
        Response response = subscriptionsResource.exportSubscription(
            ModuleType.Booking, null, false, 500, null, null
        );
        
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportSubscription - with valid ftpId - should return response with excel")
    void exportSubscription_withValidFtpId_shouldReturnResponseWithExcel() {
        Response response = subscriptionsResource.exportSubscription(
            ModuleType.Booking, null, false, null, "FTP123", null
        );
        
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportSubscription - with valid ediId - should return response with excel")
    void exportSubscription_withValidEdiId_shouldReturnResponseWithExcel() {
        Response response = subscriptionsResource.exportSubscription(
            ModuleType.Booking, null, false, null, null, "EDI123"
        );
        
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportSubscription - with all params null or empty - should throw WebApplicationException")
    void exportSubscription_withAllParamsNullOrEmpty_shouldThrowWebApplicationException() {
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.exportSubscription(
                ModuleType.Booking, null, false, null, null, null
            )
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("exportSubscription - with zero inttraCompanyId - should throw WebApplicationException")
    void exportSubscription_withZeroInttraCompanyId_shouldThrowWebApplicationException() {
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            subscriptionsResource.exportSubscription(
                ModuleType.Booking, 0, false, null, null, null
            )
        );
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // getPreferenceValuesForFieldInclusion Tests
    
    @Test
    @DisplayName("getPreferenceValuesForFieldInclusion - with Booking module - should return grouped preferences")
    void getPreferenceValuesForFieldInclusion_withBookingModule_shouldReturnGroupedPreferences() {
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("Booking");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("getPreferenceValuesForFieldInclusion - with ShippingInstruction module - should return grouped preferences")
    void getPreferenceValuesForFieldInclusion_withShippingInstructionModule_shouldReturnGroupedPreferences() {
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("ShippingInstruction");
        
        assertNotNull(result);
    }

    // getPreferenceDefinitions Tests
    
    @Test
    @DisplayName("getPreferenceDefinitions - with Booking module - should return preferences")
    void getPreferenceDefinitions_withBookingModule_shouldReturnPreferences() {
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("Booking");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("getPreferenceDefinitions - with ShippingInstruction module - should return preferences")
    void getPreferenceDefinitions_withShippingInstructionModule_shouldReturnPreferences() {
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("ShippingInstruction");
        
        assertNotNull(result);
    }

    // Helper Methods
    
    private Subscription createTestSubscription(String hashKey, ModuleType moduleType, Integer companyId) {
        Subscription subscription = new Subscription();
        subscription.setHashKey(hashKey);
        subscription.setModuleType(moduleType);
        subscription.setInttraCompanyId(companyId);
        subscription.setName("Test Subscription");
        subscription.setActiveFlag(true);
        return subscription;
    }
}

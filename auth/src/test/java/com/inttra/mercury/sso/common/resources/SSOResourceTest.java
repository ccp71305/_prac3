package com.inttra.mercury.sso.common.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.services.SSOService;
import com.inttra.mercury.sso.common.services.UrlMappingMaintenanceService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class SSOResourceTest {

    private SSOResource ssoResource;

    @Mock
    private SSOService ssoService;

    @Mock
    private UrlMappingMaintenanceService urlMappingMaintenanceService;

    @Mock
    private HttpServletResponse httpServletResponse;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Before
    public void setUp() {
        ssoResource = new SSOResource(ssoService, urlMappingMaintenanceService);
    }

    // Test getMappedUrl
    @Test
    public void testGetMappedUrl_Success() {
        String encodedParams = "eyJhcHBOYW1lIjoiZGFzaGJvYXJkIn0=";
        String expectedUrl = "https://my.inttra.com/dashboard";
        when(ssoService.getMappedUrl(encodedParams)).thenReturn(expectedUrl);

        String result = ssoResource.getMappedUrl(encodedParams);

        assertEquals(expectedUrl, result);
        verify(ssoService, times(1)).getMappedUrl(encodedParams);
        verifyNoMoreInteractions(ssoService);
    }

    @Test
    public void testGetMappedUrl_WithNullParams() {
        when(ssoService.getMappedUrl(null)).thenReturn(null);

        String result = ssoResource.getMappedUrl(null);

        assertNull(result);
        verify(ssoService, times(1)).getMappedUrl(null);
    }

    @Test
    public void testGetMappedUrl_WithEmptyParams() {
        String emptyParams = "";
        String expectedUrl = "https://my.inttra.com/default";
        when(ssoService.getMappedUrl(emptyParams)).thenReturn(expectedUrl);

        String result = ssoResource.getMappedUrl(emptyParams);

        assertEquals(expectedUrl, result);
        verify(ssoService, times(1)).getMappedUrl(emptyParams);
    }

    // Test getUserSession
    @Test
    public void testGetUserSession_Success() {
        String refererHost = "aHR0cHM6Ly9leGFtcGxlLmNvbQ==";
        String destinationParams = "eyJhcHBOYW1lIjoiZGFzaGJvYXJkIn0=";
        doNothing().when(ssoService).getUserSession(httpServletResponse, refererHost, destinationParams);

        ssoResource.getUserSession(httpServletResponse, refererHost, destinationParams);

        verify(ssoService, times(1)).getUserSession(httpServletResponse, refererHost, destinationParams);
        verifyNoMoreInteractions(ssoService);
    }

    @Test
    public void testGetUserSession_WithDifferentParameters() {
        String refererHost = "encoded_referer";
        String destinationParams = "encoded_destination";
        doNothing().when(ssoService).getUserSession(httpServletResponse, refererHost, destinationParams);

        ssoResource.getUserSession(httpServletResponse, refererHost, destinationParams);

        ArgumentCaptor<String> refererCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> destCaptor = ArgumentCaptor.forClass(String.class);
        verify(ssoService, times(1)).getUserSession(any(HttpServletResponse.class), refererCaptor.capture(), destCaptor.capture());
        
        assertEquals(refererHost, refererCaptor.getValue());
        assertEquals(destinationParams, destCaptor.getValue());
    }

    // Test getUrlMapping
    @Test
    public void testGetUrlMapping_WithId() {
        Integer id = 100;
        UrlDetail expectedDetail = UrlDetail.builder().id(100).component("Dashboard").build();
        when(urlMappingMaintenanceService.getUrlMappingById(id)).thenReturn(expectedDetail);

        List<UrlDetail> result = ssoResource.getUrlMapping(id, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDetail, result.get(0));
        verify(urlMappingMaintenanceService, times(1)).getUrlMappingById(id);
        verify(urlMappingMaintenanceService, never()).getUrlMappingByComponent(anyString());
    }

    @Test
    public void testGetUrlMapping_WithComponent() {
        String component = "Booking";
        List<UrlDetail> expectedList = Arrays.asList(
            UrlDetail.builder().id(1).component(component).build(),
            UrlDetail.builder().id(2).component(component).build()
        );
        when(urlMappingMaintenanceService.getUrlMappingByComponent(component)).thenReturn(expectedList);

        List<UrlDetail> result = ssoResource.getUrlMapping(null, component);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(urlMappingMaintenanceService, times(1)).getUrlMappingByComponent(component);
        verify(urlMappingMaintenanceService, never()).getUrlMappingById(anyInt());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetUrlMapping_WithBothIdAndComponent() {
        ssoResource.getUrlMapping(100, "Dashboard");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetUrlMapping_WithNeitherIdNorComponent() {
        ssoResource.getUrlMapping(null, null);
    }

    @Test
    public void testGetUrlMapping_WithEmptyComponent() {
        // Empty string is considered null by Strings.isNullOrEmpty()
        // So having id=100 and component="" is valid (only id is provided)
        Integer id = 100;
        UrlDetail expectedDetail = UrlDetail.builder().id(100).component("Dashboard").build();
        when(urlMappingMaintenanceService.getUrlMappingById(id)).thenReturn(expectedDetail);

        List<UrlDetail> result = ssoResource.getUrlMapping(id, "");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDetail, result.get(0));
        verify(urlMappingMaintenanceService, times(1)).getUrlMappingById(id);
    }

    @Test
    public void testGetUrlMapping_ComponentOnlyWithEmptyString() {
        String component = "";
        try {
            ssoResource.getUrlMapping(null, component);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("Provide either 'id' or 'component' parameter", e.getMessage());
        }
    }

    // Test upsertUrlMapping - Insert (no ID)
    @Test
    public void testUpsertUrlMapping_Insert() {
        UrlDetail urlDetail = UrlDetail.builder()
            .component("NewComponent")
            .baseUrl("https://new.inttra.com")
            .build();
        UrlDetail savedDetail = UrlDetail.builder()
            .id(150)
            .component("NewComponent")
            .baseUrl("https://new.inttra.com")
            .build();

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getName()).thenReturn("testUser");
        when(urlMappingMaintenanceService.addUrlMapping(any(InttraPrincipal.class), any(UrlDetail.class)))
            .thenReturn(savedDetail);

        UrlDetail result = ssoResource.upsertUrlMapping(securityContext, urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 150, result.getId());
        assertEquals("NewComponent", result.getComponent());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(urlMappingMaintenanceService, times(1)).addUrlMapping(inttraPrincipal, urlDetail);
        verify(urlMappingMaintenanceService, never()).updateUrlMapping(any(), any());
    }

    @Test
    public void testUpsertUrlMapping_Update() {
        UrlDetail urlDetail = UrlDetail.builder()
            .id(100)
            .component("UpdatedComponent")
            .baseUrl("https://updated.inttra.com")
            .build();
        UrlDetail updatedDetail = UrlDetail.builder()
            .id(100)
            .component("UpdatedComponent")
            .baseUrl("https://updated.inttra.com")
            .lastModifiedBy("testUser")
            .build();

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getName()).thenReturn("testUser");
        when(urlMappingMaintenanceService.updateUrlMapping(any(InttraPrincipal.class), any(UrlDetail.class)))
            .thenReturn(updatedDetail);

        UrlDetail result = ssoResource.upsertUrlMapping(securityContext, urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 100, result.getId());
        assertEquals("UpdatedComponent", result.getComponent());
        assertEquals("testUser", result.getLastModifiedBy());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(urlMappingMaintenanceService, times(1)).updateUrlMapping(inttraPrincipal, urlDetail);
        verify(urlMappingMaintenanceService, never()).addUrlMapping(any(), any());
    }

    @Test
    public void testUpsertUrlMapping_InsertWithAllFields() {
        UrlDetail urlDetail = UrlDetail.builder()
            .component("Dashboard")
            .baseUrl("https://my.inttra.com")
            .appName("dashboard")
            .appNameRequired(true)
            .functionRequired(false)
            .appendSlashAtEnd(false)
            .active(true)
            .build();
        UrlDetail savedDetail = UrlDetail.builder()
            .id(200)
            .component("Dashboard")
            .baseUrl("https://my.inttra.com")
            .createdBy("adminUser")
            .lastModifiedBy("adminUser")
            .build();

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(urlMappingMaintenanceService.addUrlMapping(any(InttraPrincipal.class), any(UrlDetail.class)))
            .thenReturn(savedDetail);

        UrlDetail result = ssoResource.upsertUrlMapping(securityContext, urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 200, result.getId());
        verify(urlMappingMaintenanceService, times(1)).addUrlMapping(inttraPrincipal, urlDetail);
    }

    // Test deleteUrlMapping
    @Test
    public void testDeleteUrlMapping_Success() {
        Integer id = 100;
        doNothing().when(urlMappingMaintenanceService).deleteUrlMapping(id);

        ssoResource.deleteUrlMapping(id);

        verify(urlMappingMaintenanceService, times(1)).deleteUrlMapping(id);
        verifyNoMoreInteractions(urlMappingMaintenanceService);
    }

    @Test
    public void testDeleteUrlMapping_WithDifferentId() {
        Integer id = 999;
        doNothing().when(urlMappingMaintenanceService).deleteUrlMapping(id);

        ssoResource.deleteUrlMapping(id);

        ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(urlMappingMaintenanceService, times(1)).deleteUrlMapping(idCaptor.capture());
        assertEquals(id, idCaptor.getValue());
    }

    @Test
    public void testDeleteUrlMapping_WithZeroId() {
        Integer id = 0;
        doNothing().when(urlMappingMaintenanceService).deleteUrlMapping(id);

        ssoResource.deleteUrlMapping(id);

        verify(urlMappingMaintenanceService, times(1)).deleteUrlMapping(id);
    }

    // Test getAuthProviderName
    @Test
    public void testGetAuthProviderName_ReturnsMultipleProviders() {
        List<String> expectedProviders = Arrays.asList("GOOGLE", "E2OPEN", "OKTA");
        when(ssoService.getAuthProviderNames()).thenReturn(expectedProviders);

        List<String> result = ssoResource.getAuthProviderName();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("GOOGLE"));
        assertTrue(result.contains("E2OPEN"));
        assertTrue(result.contains("OKTA"));
        verify(ssoService, times(1)).getAuthProviderNames();
        verifyNoMoreInteractions(ssoService);
    }

    @Test
    public void testGetAuthProviderName_ReturnsEmptyList() {
        when(ssoService.getAuthProviderNames()).thenReturn(Collections.emptyList());

        List<String> result = ssoResource.getAuthProviderName();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(ssoService, times(1)).getAuthProviderNames();
    }

    @Test
    public void testGetAuthProviderName_ReturnsSingleProvider() {
        List<String> expectedProviders = Collections.singletonList("SAML_IDP");
        when(ssoService.getAuthProviderNames()).thenReturn(expectedProviders);

        List<String> result = ssoResource.getAuthProviderName();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SAML_IDP", result.get(0));
        verify(ssoService, times(1)).getAuthProviderNames();
    }

    @Test
    public void testGetAuthProviderName_ReturnsNull() {
        when(ssoService.getAuthProviderNames()).thenReturn(null);

        List<String> result = ssoResource.getAuthProviderName();

        assertNull(result);
        verify(ssoService, times(1)).getAuthProviderNames();
    }
}

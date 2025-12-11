package com.inttra.mercury.oceanschedules.resources;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.oceanschedules.service.OSProcessService;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OSProcessResourceTest {

    @Mock
    private OSProcessService osProcessService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private UriInfo uriInfo;

    private OSProcessResource resource;

    @BeforeEach
    public void setUp() {
        resource = new OSProcessResource(osProcessService);
        lenient().when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());
    }

    // ==================== startStaging Tests ====================

    @Test
    public void testStartStaging_WithValidScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU,MSCU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Arrays.asList(
                ImmutableMap.of("scac", "MAEU", "status", "success"),
                ImmutableMap.of("scac", "MSCU", "status", "success")
        );
        when(osProcessService.startStaging(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startStaging(securityContext, uriInfo);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        verify(osProcessService).startStaging(Arrays.asList("MAEU", "MSCU"));
    }

    @Test
    public void testStartStaging_WithEmptyScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Collections.emptyList();
        when(osProcessService.startStaging(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startStaging(securityContext, uriInfo);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startStaging(Collections.emptyList());
    }

    @Test
    public void testStartStaging_WithNoQueryParams() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());

        List<Map> expectedResult = Collections.emptyList();
        when(osProcessService.startStaging(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startStaging(securityContext, uriInfo);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startStaging(Collections.emptyList());
    }

    @Test
    public void testStartStaging_WithInvalidQueryParam() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("invalid", "value");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        // Act
        Response response = resource.startStaging(securityContext, uriInfo);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
        verify(osProcessService, never()).startStaging(anyList());
    }

    @Test
    public void testStartStaging_WithNullUriInfo() {
        // Arrange
        List<Map> expectedResult = Collections.emptyList();
        when(osProcessService.startStaging(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startStaging(securityContext, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startStaging(Collections.emptyList());
    }

    // ==================== startLoader Tests ====================

    @Test
    public void testStartLoader_WithValidScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU,MSCU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Arrays.asList(
                ImmutableMap.of("scac", "MAEU", "status", "success"),
                ImmutableMap.of("scac", "MSCU", "status", "success")
        );
        when(osProcessService.startLoader(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startLoader(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        verify(osProcessService).startLoader(Arrays.asList("MAEU", "MSCU"));
    }

    @Test
    public void testStartLoader_WithMetaData() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());
        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");
        metaData.setFileName("test-file.json");

        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("status", "success"));
        when(osProcessService.startLoader(any(MetaData.class))).thenReturn(expectedResult);

        // Act
        Response response = resource.startLoader(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startLoader(metaData);
    }

    @Test
    public void testStartLoader_WithBothScacsAndMetaData_ReturnsError() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");

        // Act
        Response response = resource.startLoader(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
        verify(osProcessService, never()).startLoader(anyList());
        verify(osProcessService, never()).startLoader(any(MetaData.class));
    }

    @Test
    public void testStartLoader_WithNoInput_ReturnsError() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());

        // Act
        Response response = resource.startLoader(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
        assertTrue(entity.get(0).get("ERROR").toString().contains("Missing input"));
    }

    @Test
    public void testStartLoader_WithInvalidQueryParam() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("invalid", "value");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        // Act
        Response response = resource.startLoader(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    // ==================== startOutbound Tests ====================

    @Test
    public void testStartOutbound_WithValidScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU,MSCU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Arrays.asList(
                ImmutableMap.of("scac", "MAEU", "status", "success"),
                ImmutableMap.of("scac", "MSCU", "status", "success")
        );
        when(osProcessService.startOutbound(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        verify(osProcessService).startOutbound(Arrays.asList("MAEU", "MSCU"));
    }

    @Test
    public void testStartOutbound_WithScacsAndInttraCompanyIds() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU");
        queryParams.putSingle("inttraCompanyIds", "123,456");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("status", "success"));
        when(osProcessService.startOutbound(anyList(), anyString())).thenReturn(expectedResult);

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startOutbound(Collections.singletonList("MAEU"), "123,456");
    }

    @Test
    public void testStartOutbound_WithMetaData() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());
        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");
        metaData.setFileName("test-file.json");

        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("status", "success"));
        when(osProcessService.startOutbound(any(MetaData.class))).thenReturn(expectedResult);

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startOutbound(metaData);
    }

    @Test
    public void testStartOutbound_WithBothScacsAndMetaData_ReturnsError() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    @Test
    public void testStartOutbound_WithNoInput_ReturnsError() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    @Test
    public void testStartOutbound_WithInvalidQueryParam() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("invalid", "value");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    // ==================== purge Tests ====================

    @Test
    public void testPurge_WithValidScac() {
        // Arrange
        String scac = "MAEU";
        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("scac", "MAEU", "status", "deleted"));
        when(osProcessService.purgeData(scac)).thenReturn(expectedResult);

        // Act
        Response response = resource.purge(securityContext, scac);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        verify(osProcessService).purgeData(scac);
    }

    @Test
    public void testPurge_WithNullScac_ReturnsError() {
        // Act
        Response response = resource.purge(securityContext, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals("Missing SCAC code", response.getEntity());
        verify(osProcessService, never()).purgeData(anyString());
    }

    @Test
    public void testPurge_WithEmptyScac_ReturnsError() {
        // Act
        Response response = resource.purge(securityContext, "");

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals("Missing SCAC code", response.getEntity());
        verify(osProcessService, never()).purgeData(anyString());
    }

    // ==================== startAggregator Tests ====================

    @Test
    public void testStartAggregator_WithValidScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU,MSCU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Arrays.asList(
                ImmutableMap.of("scac", "MAEU", "status", "success"),
                ImmutableMap.of("scac", "MSCU", "status", "success")
        );
        when(osProcessService.startAggregator(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startAggregator(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        verify(osProcessService).startAggregator(Arrays.asList("MAEU", "MSCU"));
    }

    @Test
    public void testStartAggregator_WithMetaData() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());
        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");
        metaData.setFileName("test-file.json");

        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("status", "success"));
        when(osProcessService.startAggregator(any(MetaData.class))).thenReturn(expectedResult);

        // Act
        Response response = resource.startAggregator(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startAggregator(metaData);
    }

    @Test
    public void testStartAggregator_WithBothScacsAndMetaData_ReturnsError() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        MetaData metaData = new MetaData();
        metaData.setBucket("test-bucket");

        // Act
        Response response = resource.startAggregator(securityContext, uriInfo, metaData);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    @Test
    public void testStartAggregator_WithNoInput_ReturnsError() {
        // Arrange
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());

        // Act
        Response response = resource.startAggregator(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    @Test
    public void testStartAggregator_WithInvalidQueryParam() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("invalid", "value");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        // Act
        Response response = resource.startAggregator(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        List<Map> entity = (List<Map>) response.getEntity();
        assertTrue(entity.get(0).containsKey("ERROR"));
    }

    // ==================== Edge Cases ====================

    @Test
    public void testStartStaging_WithMultipleScacs() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU,MSCU,HLCU,CMDU");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Arrays.asList(
                ImmutableMap.of("scac", "MAEU", "status", "success"),
                ImmutableMap.of("scac", "MSCU", "status", "success"),
                ImmutableMap.of("scac", "HLCU", "status", "success"),
                ImmutableMap.of("scac", "CMDU", "status", "success")
        );
        when(osProcessService.startStaging(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startStaging(securityContext, uriInfo);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startStaging(Arrays.asList("MAEU", "MSCU", "HLCU", "CMDU"));
    }

    @Test
    public void testStartOutbound_WithInttraCompanyIdsOnly() {
        // Arrange
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("scacs", "MAEU");
        queryParams.putSingle("inttraCompanyIds", "");
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);

        List<Map> expectedResult = Collections.singletonList(ImmutableMap.of("status", "success"));
        when(osProcessService.startOutbound(anyList())).thenReturn(expectedResult);

        // Act
        Response response = resource.startOutbound(securityContext, uriInfo, null);

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(osProcessService).startOutbound(Collections.singletonList("MAEU"));
    }
}

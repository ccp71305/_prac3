package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class CarrierResourceTest {

    @Mock
    private CarrierService carrierService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private CarrierResource carrierResource;

    @BeforeEach
    public void setUp() {
        carrierResource = new CarrierResource(carrierService);
        lenient().when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    @Test
    public void testGet_ReturnsCarrierDataList() {
        // Arrange
        List<CarrierData> expectedCarriers = new ArrayList<>();
        CarrierData carrier1 = new CarrierData();
        carrier1.setScacCode("MSCU");
        expectedCarriers.add(carrier1);
        
        when(carrierService.getCarriers()).thenReturn(expectedCarriers);

        // Act
        Response response = carrierResource.get();

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(expectedCarriers, response.getEntity());
        verify(carrierService).getCarriers();
    }

    @Test
    public void testGetPortPairs_WithNoParameters_ReturnsAllPortPairs() {
        // Arrange
        List<PortPair> expectedPortPairs = new ArrayList<>();
        PortPair portPair = new PortPair();
        portPair.setId(1);
        expectedPortPairs.add(portPair);
        
        when(carrierService.getAllCarrierPortPairs()).thenReturn(expectedPortPairs);

        // Act
        List<PortPair> result = carrierResource.getPortPairs(null, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPairs, result);
        verify(carrierService).getAllCarrierPortPairs();
        verify(carrierService, never()).getPortPairs(anyString(), anyString(), anyString(), anyBoolean());
    }

    @Test
    public void testGetPortPairs_WithScacParameter_ReturnsFilteredPortPairs() {
        // Arrange
        String scac = "MSCU";
        List<PortPair> expectedPortPairs = new ArrayList<>();
        PortPair portPair = new PortPair();
        portPair.setScac(scac);
        expectedPortPairs.add(portPair);
        
        when(carrierService.getPortPairs(eq(scac), isNull(), isNull(), isNull())).thenReturn(expectedPortPairs);

        // Act
        List<PortPair> result = carrierResource.getPortPairs(scac, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPairs, result);
        verify(carrierService).getPortPairs(eq(scac), isNull(), isNull(), isNull());
        verify(carrierService, never()).getAllCarrierPortPairs();
    }

    @Test
    public void testGetPortPairs_WithAllParameters_ReturnsFilteredPortPairs() {
        // Arrange
        String scac = "MSCU";
        String loadPort = "USNYC";
        String destPort = "GBLON";
        Boolean supported = true;
        List<PortPair> expectedPortPairs = new ArrayList<>();
        
        when(carrierService.getPortPairs(scac, loadPort, destPort, supported)).thenReturn(expectedPortPairs);

        // Act
        List<PortPair> result = carrierResource.getPortPairs(scac, loadPort, destPort, supported);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPairs, result);
        verify(carrierService).getPortPairs(scac, loadPort, destPort, supported);
    }

    @Test
    public void testGetCarrierPortPairById_ValidId_ReturnsPortPair() {
        // Arrange
        Integer id = 1;
        PortPair expectedPortPair = new PortPair();
        expectedPortPair.setId(id);
        
        when(carrierService.getCarrierPortPairById(id)).thenReturn(expectedPortPair);

        // Act
        PortPair result = carrierResource.getCarrierPortPairById(id);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPair, result);
        verify(carrierService).getCarrierPortPairById(id);
    }

    @Test
    public void testAddPortPair_ValidPortPair_ReturnsAddedPortPair() {
        // Arrange
        PortPair portPair = new PortPair();
        portPair.setScac("MSCU");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        
        String userId = "100";
        when(inttraPrincipal.getId()).thenReturn(userId);
        when(carrierService.addPortPair(portPair, userId)).thenReturn(portPair);

        // Act
        PortPair result = carrierResource.addPortPair(securityContext, portPair);

        // Assert
        assertNotNull(result);
        assertEquals(portPair, result);
        verify(carrierService).addPortPair(portPair, userId);
    }

    @Test
    public void testUpdatePortPair_ValidParameters_ReturnsUpdatedPortPair() {
        // Arrange
        Integer id = 1;
        boolean supportedByCarrier = true;
        String userId = "100";
        PortPair expectedPortPair = new PortPair();
        expectedPortPair.setId(id);
        
        when(inttraPrincipal.getId()).thenReturn(userId);
        when(carrierService.updateSupportedByCarrier(id, supportedByCarrier, userId)).thenReturn(expectedPortPair);

        // Act
        PortPair result = carrierResource.updatePortPair(securityContext, id, supportedByCarrier);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPair, result);
        verify(carrierService).updateSupportedByCarrier(id, supportedByCarrier, userId);
    }

    @Test
    public void testRefreshRequestPayload_ValidId_ReturnsUpdatedPortPair() {
        // Arrange
        Integer id = 1;
        String userId = "100";
        PortPair expectedPortPair = new PortPair();
        expectedPortPair.setId(id);
        
        when(inttraPrincipal.getId()).thenReturn(userId);
        when(carrierService.refreshRequestPayload(id, userId)).thenReturn(expectedPortPair);

        // Act
        PortPair result = carrierResource.refreshRequestPayload(securityContext, id);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPortPair, result);
        verify(carrierService).refreshRequestPayload(id, userId);
    }

    @Test
    public void testDeletePortPair_SuccessfulDeletion_ReturnsNoContent() {
        // Arrange
        Integer id = 1;
        when(carrierService.deletePortPair(id)).thenReturn(true);

        // Act
        Response response = carrierResource.deletePortPair(id);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(carrierService).deletePortPair(id);
    }

    @Test
    public void testDeletePortPair_FailedDeletion_ThrowsWebApplicationException() {
        // Arrange
        Integer id = 1;
        when(carrierService.deletePortPair(id)).thenReturn(false);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> carrierResource.deletePortPair(id));
        
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Failed to delete"));
        verify(carrierService).deletePortPair(id);
    }

    @Test
    public void testGetServiceEnablements_NoFilter_ReturnsAllServiceEnablements() {
        // Arrange
        List<ServiceEnablement> expectedEnablements = new ArrayList<>();
        ServiceEnablement enablement1 = new ServiceEnablement();
        enablement1.setExternalServiceName("Service1");
        expectedEnablements.add(enablement1);
        
        when(carrierService.getAllServiceEnablements()).thenReturn(expectedEnablements);

        // Act
        List<ServiceEnablement> result = carrierResource.getServiceEnablements(null);

        // Assert
        assertNotNull(result);
        assertEquals(expectedEnablements, result);
        verify(carrierService).getAllServiceEnablements();
    }

    @Test
    public void testGetServiceEnablements_WithFilter_ReturnsFilteredServiceEnablements() {
        // Arrange
        String serviceName = "Service1";
        List<ServiceEnablement> allEnablements = new ArrayList<>();
        ServiceEnablement enablement1 = new ServiceEnablement();
        enablement1.setExternalServiceName(serviceName);
        allEnablements.add(enablement1);
        
        ServiceEnablement enablement2 = new ServiceEnablement();
        enablement2.setExternalServiceName("Service2");
        allEnablements.add(enablement2);
        
        when(carrierService.getAllServiceEnablements()).thenReturn(allEnablements);

        // Act
        List<ServiceEnablement> result = carrierResource.getServiceEnablements(serviceName);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(serviceName, result.get(0).getExternalServiceName());
    }

    @Test
    public void testAddServiceEnablement_ValidServiceEnablement_ReturnsAddedEnablement() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName("NewService");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(60);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(carrierService.getAllServiceEnablements()).thenReturn(new ArrayList<>());
        when(carrierService.addServiceEnablement(serviceEnablement, inttraPrincipal)).thenReturn(serviceEnablement);

        // Act
        ServiceEnablement result = carrierResource.addServiceEnablement(serviceEnablement, securityContext);

        // Assert
        assertNotNull(result);
        assertEquals(serviceEnablement, result);
        verify(carrierService).addServiceEnablement(serviceEnablement, inttraPrincipal);
    }

    @Test
    public void testAddServiceEnablement_NonAdminUser_ThrowsForbiddenException() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        when(inttraPrincipal.getCompanyId()).thenReturn(2000); // Not admin company

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.addServiceEnablement(serviceEnablement, securityContext));
        
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    public void testAddServiceEnablement_MissingMandatoryFields_ThrowsBadRequestException() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName(""); // Empty name
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.addServiceEnablement(serviceEnablement, securityContext));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Mandatory fields missing"));
    }

    @Test
    public void testAddServiceEnablement_InvalidTokenInterval_ThrowsBadRequestException() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName("Service1");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(0); // Invalid: must be > 0
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.addServiceEnablement(serviceEnablement, securityContext));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Token interval and count must be greater than zero"));
    }

    @Test
    public void testAddServiceEnablement_InvalidTimeUnit_ThrowsBadRequestException() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName("Service1");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(60);
        serviceEnablement.setTokenIntervalUnit("INVALID_UNIT");
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.addServiceEnablement(serviceEnablement, securityContext));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Invalid tokenIntervalUnit"));
    }

    @Test
    public void testAddServiceEnablement_DuplicateServiceName_ThrowsBadRequestException() {
        // Arrange
        ServiceEnablement newServiceEnablement = new ServiceEnablement();
        newServiceEnablement.setExternalServiceName("ExistingService");
        newServiceEnablement.setTokenCount(100);
        newServiceEnablement.setTokenInterval(60);
        newServiceEnablement.setTokenIntervalUnit("SECONDS");
        
        ServiceEnablement existingServiceEnablement = new ServiceEnablement();
        existingServiceEnablement.setExternalServiceName("ExistingService");
        
        List<ServiceEnablement> existingList = new ArrayList<>();
        existingList.add(existingServiceEnablement);
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(carrierService.getAllServiceEnablements()).thenReturn(existingList);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.addServiceEnablement(newServiceEnablement, securityContext));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    public void testUpdateServiceEnablement_ValidUpdate_ReturnsUpdatedEnablement() {
        // Arrange
        Integer id = 1;
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(id);
        serviceEnablement.setExternalServiceName("UpdatedService");
        serviceEnablement.setTokenCount(200);
        serviceEnablement.setTokenInterval(120);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        
        ServiceEnablement existingEnablement = new ServiceEnablement();
        existingEnablement.setId(id);
        existingEnablement.setExternalServiceName("OldService");
        existingEnablement.setCreatedDate(java.time.LocalDateTime.now());
        existingEnablement.setCreatedBy("50");
        
        List<ServiceEnablement> existingList = new ArrayList<>();
        existingList.add(existingEnablement);
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(carrierService.getAllServiceEnablements()).thenReturn(existingList);
        when(carrierService.updateServiceEnablement(serviceEnablement, inttraPrincipal)).thenReturn(serviceEnablement);

        // Act
        ServiceEnablement result = carrierResource.updateServiceEnablement(serviceEnablement, securityContext, id);

        // Assert
        assertNotNull(result);
        assertEquals(serviceEnablement, result);
        verify(carrierService).updateServiceEnablement(serviceEnablement, inttraPrincipal);
    }

    @Test
    public void testUpdateServiceEnablement_NonAdminUser_ThrowsForbiddenException() {
        // Arrange
        Integer id = 1;
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(id);
        
        when(inttraPrincipal.getCompanyId()).thenReturn(2000); // Not admin

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.updateServiceEnablement(serviceEnablement, securityContext, id));
        
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    public void testUpdateServiceEnablement_NullPathId_ThrowsBadRequestException() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.updateServiceEnablement(serviceEnablement, securityContext, null));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Path param id is missing"));
    }

    @Test
    public void testUpdateServiceEnablement_IdMismatch_ThrowsBadRequestException() {
        // Arrange
        Integer pathId = 1;
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(2); // Different from path param
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.updateServiceEnablement(serviceEnablement, securityContext, pathId));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("mismatch"));
    }

    @Test
    public void testUpdateServiceEnablement_NonExistentId_ThrowsBadRequestException() {
        // Arrange
        Integer id = 999;
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(id);
        serviceEnablement.setExternalServiceName("Service1");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(60);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(carrierService.getAllServiceEnablements()).thenReturn(new ArrayList<>());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.updateServiceEnablement(serviceEnablement, securityContext, id));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("No ServiceEnablement exist"));
    }

    @Test
    public void testUpdateServiceEnablement_ConflictingServiceName_ThrowsBadRequestException() {
        // Arrange
        Integer id = 1;
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(id);
        serviceEnablement.setExternalServiceName("ConflictingService");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(60);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        
        ServiceEnablement existingEnablement = new ServiceEnablement();
        existingEnablement.setId(id);
        existingEnablement.setExternalServiceName("OldService");
        existingEnablement.setCreatedDate(java.time.LocalDateTime.now());
        existingEnablement.setCreatedBy("50");
        
        ServiceEnablement conflictingEnablement = new ServiceEnablement();
        conflictingEnablement.setId(2); // Different ID
        conflictingEnablement.setExternalServiceName("ConflictingService");
        
        List<ServiceEnablement> existingList = new ArrayList<>();
        existingList.add(existingEnablement);
        existingList.add(conflictingEnablement);
        
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(carrierService.getAllServiceEnablements()).thenReturn(existingList);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> carrierResource.updateServiceEnablement(serviceEnablement, securityContext, id));
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Another record exist"));
    }

    @Test
    public void testGetServiceEnablements_NullList_ReturnsNull() {
        // Arrange
        when(carrierService.getAllServiceEnablements()).thenReturn(null);

        // Act
        List<ServiceEnablement> result = carrierResource.getServiceEnablements("SomeService");

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetServiceEnablements_EmptyString_ReturnsAllEnablements() {
        // Arrange
        List<ServiceEnablement> expectedEnablements = new ArrayList<>();
        ServiceEnablement enablement1 = new ServiceEnablement();
        enablement1.setExternalServiceName("Service1");
        expectedEnablements.add(enablement1);
        
        when(carrierService.getAllServiceEnablements()).thenReturn(expectedEnablements);

        // Act
        List<ServiceEnablement> result = carrierResource.getServiceEnablements("");

        // Assert
        assertNotNull(result);
        assertEquals(expectedEnablements, result);
    }
}

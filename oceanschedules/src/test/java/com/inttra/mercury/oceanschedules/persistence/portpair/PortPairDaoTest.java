package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortPairDaoTest {

    @Mock
    private PortPairMapper portPairMapper;

    private PortPairDao portPairDao;

    @BeforeEach
    void setUp() {
        portPairDao = new PortPairDao(portPairMapper);
    }

    @Test
    void testGetAllCarrierPortPairs_ReturnsPortPairs() {
        List<PortPair> expectedList = new ArrayList<>();
        PortPair portPair1 = new PortPair();
        portPair1.setId(1);
        portPair1.setScac("MAEU");
        PortPair portPair2 = new PortPair();
        portPair2.setId(2);
        portPair2.setScac("HLCU");
        expectedList.add(portPair1);
        expectedList.add(portPair2);

        when(portPairMapper.selectAll()).thenReturn(expectedList);

        List<PortPair> result = portPairDao.getAllCarrierPortPairs();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("MAEU", result.get(0).getScac());
        assertEquals("HLCU", result.get(1).getScac());
        verify(portPairMapper).selectAll();
    }

    @Test
    void testGetAllCarrierPortPairs_ReturnsEmptyListWhenNull() {
        when(portPairMapper.selectAll()).thenReturn(null);

        List<PortPair> result = portPairDao.getAllCarrierPortPairs();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).selectAll();
    }

    @Test
    void testGetAllCarrierPortPairs_ReturnsEmptyList() {
        when(portPairMapper.selectAll()).thenReturn(new ArrayList<>());

        List<PortPair> result = portPairDao.getAllCarrierPortPairs();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).selectAll();
    }

    @Test
    void testGetPortPairs_WithAllParameters() {
        String scac = "MAEU";
        String loadPort = "USLAX";
        String destPort = "CNSHA";
        Boolean supported = true;

        List<PortPair> expectedList = new ArrayList<>();
        PortPair portPair = new PortPair();
        portPair.setScac(scac);
        portPair.setLoadPortUnCode(loadPort);
        portPair.setDestinationPortUnCode(destPort);
        portPair.setSupportedByCarrier(supported);
        expectedList.add(portPair);

        when(portPairMapper.select(scac, loadPort, destPort, supported)).thenReturn(expectedList);

        List<PortPair> result = portPairDao.getPortPairs(scac, loadPort, destPort, supported);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(scac, result.get(0).getScac());
        assertEquals(loadPort, result.get(0).getLoadPortUnCode());
        assertEquals(destPort, result.get(0).getDestinationPortUnCode());
        verify(portPairMapper).select(scac, loadPort, destPort, supported);
    }

    @Test
    void testGetPortPairs_ReturnsEmptyListWhenNull() {
        String scac = "MAEU";
        String loadPort = "USLAX";
        String destPort = "CNSHA";
        Boolean supported = false;

        when(portPairMapper.select(scac, loadPort, destPort, supported)).thenReturn(null);

        List<PortPair> result = portPairDao.getPortPairs(scac, loadPort, destPort, supported);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).select(scac, loadPort, destPort, supported);
    }

    @Test
    void testGetPortPairs_WithNullParameters() {
        when(portPairMapper.select(null, null, null, null)).thenReturn(new ArrayList<>());

        List<PortPair> result = portPairDao.getPortPairs(null, null, null, null);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).select(null, null, null, null);
    }

    @Test
    void testGetCarrierPortPairById_Found() {
        Integer id = 123;
        PortPair expectedPortPair = new PortPair();
        expectedPortPair.setId(id);
        expectedPortPair.setScac("MAEU");

        when(portPairMapper.selectById(id)).thenReturn(expectedPortPair);

        Optional<PortPair> result = portPairDao.getCarrierPortPairById(id);

        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        assertEquals("MAEU", result.get().getScac());
        verify(portPairMapper).selectById(id);
    }

    @Test
    void testGetCarrierPortPairById_NotFound() {
        Integer id = 999;
        when(portPairMapper.selectById(id)).thenReturn(null);

        Optional<PortPair> result = portPairDao.getCarrierPortPairById(id);

        assertFalse(result.isPresent());
        verify(portPairMapper).selectById(id);
    }

    @Test
    void testAddPortPair() {
        PortPair portPair = new PortPair();
        portPair.setScac("MAEU");
        portPair.setLoadPortUnCode("USLAX");
        portPair.setDestinationPortUnCode("CNSHA");
        String userId = "testUser";
        int expectedCount = 1;

        when(portPairMapper.insertPortPair(portPair)).thenReturn(expectedCount);

        int result = portPairDao.addPortPair(portPair, userId);

        assertEquals(expectedCount, result);
        assertEquals(userId, portPair.getCreatedBy());
        assertEquals(userId, portPair.getLastModifiedBy());
        verify(portPairMapper).insertPortPair(portPair);
    }

    @Test
    void testAddPortPair_ReturnsZero() {
        PortPair portPair = new PortPair();
        String userId = "testUser";

        when(portPairMapper.insertPortPair(portPair)).thenReturn(0);

        int result = portPairDao.addPortPair(portPair, userId);

        assertEquals(0, result);
        verify(portPairMapper).insertPortPair(portPair);
    }

    @Test
    void testUpdateSupportedByCarrier() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setSupportedByCarrier(true);
        int expectedCount = 1;

        when(portPairMapper.updateSupportedByCarrier(portPair)).thenReturn(expectedCount);

        int result = portPairDao.updateSupportedByCarrier(portPair);

        assertEquals(expectedCount, result);
        verify(portPairMapper).updateSupportedByCarrier(portPair);
    }

    @Test
    void testUpdateSupportedByCarrier_NotFound() {
        PortPair portPair = new PortPair();
        portPair.setId(999);

        when(portPairMapper.updateSupportedByCarrier(portPair)).thenReturn(0);

        int result = portPairDao.updateSupportedByCarrier(portPair);

        assertEquals(0, result);
        verify(portPairMapper).updateSupportedByCarrier(portPair);
    }

    @Test
    void testUpdateRequestPayload() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setRequestPayload("{\"key\":\"value\"}");
        int expectedCount = 1;

        when(portPairMapper.updateRequestPayload(portPair)).thenReturn(expectedCount);

        int result = portPairDao.updateRequestPayload(portPair);

        assertEquals(expectedCount, result);
        verify(portPairMapper).updateRequestPayload(portPair);
    }

    @Test
    void testUpdateRequestPayload_NotFound() {
        PortPair portPair = new PortPair();
        portPair.setId(999);

        when(portPairMapper.updateRequestPayload(portPair)).thenReturn(0);

        int result = portPairDao.updateRequestPayload(portPair);

        assertEquals(0, result);
        verify(portPairMapper).updateRequestPayload(portPair);
    }

    @Test
    void testDeletePortPair() {
        Integer id = 1;
        int expectedCount = 1;

        when(portPairMapper.delete(id)).thenReturn(expectedCount);

        int result = portPairDao.deletePortPair(id);

        assertEquals(expectedCount, result);
        verify(portPairMapper).delete(id);
    }

    @Test
    void testDeletePortPair_NotFound() {
        Integer id = 999;

        when(portPairMapper.delete(id)).thenReturn(0);

        int result = portPairDao.deletePortPair(id);

        assertEquals(0, result);
        verify(portPairMapper).delete(id);
    }

    @Test
    void testGetScacsFromPortpair() {
        Set<String> expectedScacs = new HashSet<>();
        expectedScacs.add("MAEU");
        expectedScacs.add("HLCU");
        expectedScacs.add("CMDU");

        when(portPairMapper.selectUniqueScacsFromPortpair()).thenReturn(expectedScacs);

        Set<String> result = portPairDao.getScacsFromPortpair();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("MAEU"));
        assertTrue(result.contains("HLCU"));
        assertTrue(result.contains("CMDU"));
        verify(portPairMapper).selectUniqueScacsFromPortpair();
    }

    @Test
    void testGetScacsFromPortpair_EmptySet() {
        when(portPairMapper.selectUniqueScacsFromPortpair()).thenReturn(new HashSet<>());

        Set<String> result = portPairDao.getScacsFromPortpair();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).selectUniqueScacsFromPortpair();
    }

    @Test
    void testGetScacsFromPortpair_ReturnsNull() {
        when(portPairMapper.selectUniqueScacsFromPortpair()).thenReturn(null);

        Set<String> result = portPairDao.getScacsFromPortpair();

        assertNull(result);
        verify(portPairMapper).selectUniqueScacsFromPortpair();
    }

    @Test
    void testGetAllServiceEnablements() {
        List<ServiceEnablement> expectedList = new ArrayList<>();
        ServiceEnablement se1 = new ServiceEnablement();
        se1.setId(1);
        se1.setExternalServiceName("Service1");
        ServiceEnablement se2 = new ServiceEnablement();
        se2.setId(2);
        se2.setExternalServiceName("Service2");
        expectedList.add(se1);
        expectedList.add(se2);

        when(portPairMapper.getServiceEnablements()).thenReturn(expectedList);

        List<ServiceEnablement> result = portPairDao.getAllServiceEnablements();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Service1", result.get(0).getExternalServiceName());
        assertEquals("Service2", result.get(1).getExternalServiceName());
        verify(portPairMapper).getServiceEnablements();
    }

    @Test
    void testGetAllServiceEnablements_EmptyList() {
        when(portPairMapper.getServiceEnablements()).thenReturn(new ArrayList<>());

        List<ServiceEnablement> result = portPairDao.getAllServiceEnablements();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(portPairMapper).getServiceEnablements();
    }

    @Test
    void testGetAllServiceEnablements_ReturnsNull() {
        when(portPairMapper.getServiceEnablements()).thenReturn(null);

        List<ServiceEnablement> result = portPairDao.getAllServiceEnablements();

        assertNull(result);
        verify(portPairMapper).getServiceEnablements();
    }

    @Test
    void testAddServiceEnablement() {
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName("TestService");
        serviceEnablement.setApplication("OceanSchedules");
        serviceEnablement.setEnabledFlag(true);
        int expectedCount = 1;

        when(portPairMapper.addServiceEnablement(serviceEnablement)).thenReturn(expectedCount);

        ServiceEnablement result = portPairDao.addServiceEnablement(serviceEnablement);

        assertNotNull(result);
        assertSame(serviceEnablement, result);
        assertEquals("TestService", result.getExternalServiceName());
        verify(portPairMapper).addServiceEnablement(serviceEnablement);
    }

    @Test
    void testAddServiceEnablement_ReturnsZero() {
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setExternalServiceName("TestService");

        when(portPairMapper.addServiceEnablement(serviceEnablement)).thenReturn(0);

        ServiceEnablement result = portPairDao.addServiceEnablement(serviceEnablement);

        assertNotNull(result);
        assertSame(serviceEnablement, result);
        verify(portPairMapper).addServiceEnablement(serviceEnablement);
    }

    @Test
    void testUpdateServiceEnablement() {
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(1);
        serviceEnablement.setExternalServiceName("UpdatedService");
        int expectedCount = 1;

        when(portPairMapper.updateServiceEnablement(serviceEnablement)).thenReturn(expectedCount);

        ServiceEnablement result = portPairDao.updateServiceEnablement(serviceEnablement);

        assertNotNull(result);
        assertSame(serviceEnablement, result);
        assertEquals("UpdatedService", result.getExternalServiceName());
        verify(portPairMapper).updateServiceEnablement(serviceEnablement);
    }

    @Test
    void testUpdateServiceEnablement_NotFound() {
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(999);

        when(portPairMapper.updateServiceEnablement(serviceEnablement)).thenReturn(0);

        ServiceEnablement result = portPairDao.updateServiceEnablement(serviceEnablement);

        assertNotNull(result);
        assertSame(serviceEnablement, result);
        verify(portPairMapper).updateServiceEnablement(serviceEnablement);
    }
}

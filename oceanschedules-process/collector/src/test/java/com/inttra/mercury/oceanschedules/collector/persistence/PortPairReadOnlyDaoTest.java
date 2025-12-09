package com.inttra.mercury.oceanschedules.collector.persistence;

import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.ServiceEnablement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortPairReadOnlyDaoTest {

    @Mock
    private PortPairReadOnlyMapper portPairReadOnlyMapper;

    private PortPairReadOnlyDao portPairReadOnlyDao;

    @BeforeEach
    void setUp() {
        portPairReadOnlyDao = new PortPairReadOnlyDao(portPairReadOnlyMapper);
    }

    @Test
    void testCollectPortPairsReturnsListWhenMapperReturnsData() {
        List<String> scacs = Arrays.asList("MAEU", "CMDU");
        List<PortPair> expectedPortPairs = Arrays.asList(
                createPortPair(1, "USNYC", "GBLON", "MAEU"),
                createPortPair(2, "USNYC", "DEHAM", "CMDU")
        );

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(expectedPortPairs);

        List<PortPair> result = portPairReadOnlyDao.collectPortPairs(scacs);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedPortPairs, result);
        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), any(Date.class));
    }

    @Test
    void testCollectPortPairsReturnsEmptyListWhenMapperReturnsNull() {
        List<String> scacs = Arrays.asList("MAEU");

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(null);

        List<PortPair> result = portPairReadOnlyDao.collectPortPairs(scacs);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), any(Date.class));
    }

    @Test
    void testCollectPortPairsReturnsEmptyListWhenMapperReturnsEmptyList() {
        List<String> scacs = Arrays.asList("MAEU");

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(Collections.emptyList());

        List<PortPair> result = portPairReadOnlyDao.collectPortPairs(scacs);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), any(Date.class));
    }

    @Test
    void testCollectPortPairsUsesCurrentDate() {
        List<String> scacs = Arrays.asList("MAEU");
        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(Collections.emptyList());

        portPairReadOnlyDao.collectPortPairs(scacs);

        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), dateCaptor.capture());

        Date capturedDate = dateCaptor.getValue();
        assertNotNull(capturedDate);

        // Verify the date is today's date (allowing for timezone differences)
        LocalDate today = LocalDate.now();
        LocalDate capturedLocalDate = capturedDate.toLocalDate();

        // Allow for date to be today or yesterday (in case of UTC conversion)
        assertTrue(capturedLocalDate.equals(today) || capturedLocalDate.equals(today.minusDays(1)),
                "Expected date to be today or yesterday, but was: " + capturedLocalDate);
    }

    @Test
    void testCollectPortPairsWithEmptyScacList() {
        List<String> scacs = Collections.emptyList();

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(Collections.emptyList());

        List<PortPair> result = portPairReadOnlyDao.collectPortPairs(scacs);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), any(Date.class));
    }

    @Test
    void testCollectPortPairsWithMultipleScacs() {
        List<String> scacs = Arrays.asList("MAEU", "CMDU", "COSU", "HLCU");
        List<PortPair> expectedPortPairs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            expectedPortPairs.add(createPortPair(i + 1, "PORT" + i, "DEST" + i, scacs.get(i % scacs.size())));
        }

        when(portPairReadOnlyMapper.collectPortPairs(anyList(), any(Date.class)))
                .thenReturn(expectedPortPairs);

        List<PortPair> result = portPairReadOnlyDao.collectPortPairs(scacs);

        assertNotNull(result);
        assertEquals(10, result.size());
        verify(portPairReadOnlyMapper).collectPortPairs(eq(scacs), any(Date.class));
    }

    @Test
    void testIsEnabledReturnsTrueWhenMapperReturnsTrue() {
        String serviceName = "MAERSK_API";

        when(portPairReadOnlyMapper.isEnabled(serviceName))
                .thenReturn(true);

        boolean result = portPairReadOnlyDao.isEnabled(serviceName);

        assertTrue(result);
        verify(portPairReadOnlyMapper).isEnabled(serviceName);
    }

    @Test
    void testIsEnabledReturnsFalseWhenMapperReturnsFalse() {
        String serviceName = "MAERSK_API";

        when(portPairReadOnlyMapper.isEnabled(serviceName))
                .thenReturn(false);

        boolean result = portPairReadOnlyDao.isEnabled(serviceName);

        assertFalse(result);
        verify(portPairReadOnlyMapper).isEnabled(serviceName);
    }

    @Test
    void testIsEnabledReturnsFalseWhenMapperReturnsNull() {
        String serviceName = "MAERSK_API";

        when(portPairReadOnlyMapper.isEnabled(serviceName))
                .thenReturn(null);

        boolean result = portPairReadOnlyDao.isEnabled(serviceName);

        assertFalse(result);
        verify(portPairReadOnlyMapper).isEnabled(serviceName);
    }

    @Test
    void testIsEnabledWithDifferentServiceNames() {
        when(portPairReadOnlyMapper.isEnabled("SERVICE1")).thenReturn(true);
        when(portPairReadOnlyMapper.isEnabled("SERVICE2")).thenReturn(false);
        when(portPairReadOnlyMapper.isEnabled("SERVICE3")).thenReturn(null);

        assertTrue(portPairReadOnlyDao.isEnabled("SERVICE1"));
        assertFalse(portPairReadOnlyDao.isEnabled("SERVICE2"));
        assertFalse(portPairReadOnlyDao.isEnabled("SERVICE3"));

        verify(portPairReadOnlyMapper).isEnabled("SERVICE1");
        verify(portPairReadOnlyMapper).isEnabled("SERVICE2");
        verify(portPairReadOnlyMapper).isEnabled("SERVICE3");
    }

    @Test
    void testGetServiceEnablementReturnsServiceEnablementWhenFound() {
        String serviceName = "MAERSK_API";
        ServiceEnablement expected = createServiceEnablement(1L, serviceName, true);

        when(portPairReadOnlyMapper.getServiceEnablement(serviceName))
                .thenReturn(expected);

        ServiceEnablement result = portPairReadOnlyDao.getServiceEnablement(serviceName);

        assertNotNull(result);
        assertEquals(expected, result);
        assertEquals(serviceName, result.getExternalServiceName());
        assertTrue(result.isEnabledFlag());
        verify(portPairReadOnlyMapper).getServiceEnablement(serviceName);
    }

    @Test
    void testGetServiceEnablementReturnsNullWhenNotFound() {
        String serviceName = "UNKNOWN_SERVICE";

        when(portPairReadOnlyMapper.getServiceEnablement(serviceName))
                .thenReturn(null);

        ServiceEnablement result = portPairReadOnlyDao.getServiceEnablement(serviceName);

        assertNull(result);
        verify(portPairReadOnlyMapper).getServiceEnablement(serviceName);
    }

    @Test
    void testGetServiceEnablementWithDisabledService() {
        String serviceName = "DISABLED_SERVICE";
        ServiceEnablement expected = createServiceEnablement(2L, serviceName, false);

        when(portPairReadOnlyMapper.getServiceEnablement(serviceName))
                .thenReturn(expected);

        ServiceEnablement result = portPairReadOnlyDao.getServiceEnablement(serviceName);

        assertNotNull(result);
        assertFalse(result.isEnabledFlag());
        verify(portPairReadOnlyMapper).getServiceEnablement(serviceName);
    }

    @Test
    void testCollectRetryPortPairsReturnsListWhenFound() {
        List<String> scacs = Arrays.asList("MAEU", "CMDU");
        List<String> errorCodes = Arrays.asList("401", "429", "503");
        List<PortPair> expectedPortPairs = Arrays.asList(
                createPortPair(1, "USNYC", "GBLON", "MAEU"),
                createPortPair(2, "USNYC", "DEHAM", "CMDU")
        );

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(expectedPortPairs);

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedPortPairs, result);
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    @Test
    void testCollectRetryPortPairsReturnsNullWhenMapperReturnsNull() {
        List<String> scacs = Arrays.asList("MAEU");
        List<String> errorCodes = Arrays.asList("401");

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(null);

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNull(result);
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    @Test
    void testCollectRetryPortPairsReturnsEmptyListWhenNoRetries() {
        List<String> scacs = Arrays.asList("MAEU");
        List<String> errorCodes = Arrays.asList("401");

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(Collections.emptyList());

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    @Test
    void testCollectRetryPortPairsWithMultipleErrorCodes() {
        List<String> scacs = Arrays.asList("MAEU", "CMDU");
        List<String> errorCodes = Arrays.asList("401", "408", "429", "500", "503");
        List<PortPair> expectedPortPairs = Arrays.asList(
                createPortPair(1, "USNYC", "GBLON", "MAEU"),
                createPortPair(2, "USNYC", "DEHAM", "CMDU"),
                createPortPair(3, "DEHAM", "USNYC", "MAEU")
        );

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(expectedPortPairs);

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    @Test
    void testCollectRetryPortPairsWithEmptyScacList() {
        List<String> scacs = Collections.emptyList();
        List<String> errorCodes = Arrays.asList("401", "429");

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(Collections.emptyList());

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    @Test
    void testCollectRetryPortPairsWithEmptyErrorCodeList() {
        List<String> scacs = Arrays.asList("MAEU");
        List<String> errorCodes = Collections.emptyList();

        when(portPairReadOnlyMapper.collectRetryPortPairs(scacs, errorCodes))
                .thenReturn(Collections.emptyList());

        List<PortPair> result = portPairReadOnlyDao.collectRetryPortPairs(scacs, errorCodes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(portPairReadOnlyMapper).collectRetryPortPairs(scacs, errorCodes);
    }

    // Helper methods
    private PortPair createPortPair(int id, String loadPort, String destPort, String scac) {
        PortPair portPair = new PortPair();
        portPair.setId(id);
        portPair.setLoadPortUnCode(loadPort);
        portPair.setDestinationPortUnCode(destPort);
        portPair.setScac(scac);
        return portPair;
    }

    private ServiceEnablement createServiceEnablement(long id, String serviceName, boolean enabled) {
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setId(id);
        serviceEnablement.setExternalServiceName(serviceName);
        serviceEnablement.setEnabledFlag(enabled);
        serviceEnablement.setApplication("OCEANSCHEDULES");
        serviceEnablement.setDescription("Test service");
        serviceEnablement.setTokenCount(100);
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenIntervalUnit("MINUTES");
        return serviceEnablement;
    }
}

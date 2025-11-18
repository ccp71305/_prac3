package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class NetworkServiceTest {

    @Mock
    private ServiceClient client;

    private NetworkService networkService;
    @Mock
    private ServiceDefinition serviceDefinition;

    @Before
    public void setUp() {
        networkService = new NetworkService(serviceDefinition, client);
    }

    @Test
    public void getNetworkParticipant() {
        Optional<NetworkParticipant> networkParticipant = networkService.getNetworkParticipant("ABC");
        assertNotNull(networkParticipant);
    }

    /**
     * Edge case: null and empty SCAC code.
     */
    @Test
    public void testGetNetworkParticipantNullAndEmpty() {
        Optional<NetworkParticipant> resultNull = networkService.getNetworkParticipant(null);
        assertNotNull(resultNull);
        Optional<NetworkParticipant> resultEmpty = networkService.getNetworkParticipant("");
        assertNotNull(resultEmpty);
    }

    /**
     * Exception: multiple network participants found.
     */
    @Test
    public void testMultipleNetworkParticipantsException() {
        java.util.List<NetworkParticipant> multiple = java.util.Arrays.asList(new NetworkParticipant(),
                new NetworkParticipant());
        org.mockito.Mockito.when(serviceDefinition.getUri()).thenReturn("MULTI");
        org.mockito.Mockito.when(client.get(
                org.mockito.Mockito.eq("MULTI"),
                org.mockito.Mockito.any(),
                org.mockito.Mockito.any(jakarta.ws.rs.core.GenericType.class)))
                .thenReturn(java.util.Optional.of(multiple));
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            networkService.getNetworkParticipant("MULTI");
        });
        assertTrue(exception.getMessage().contains("multiple NetworkParticipant"));
    }

    /**
     * Performance test: bulk getNetworkParticipant calls.
     */
    @org.junit.jupiter.api.RepeatedTest(5)
    @org.junit.jupiter.api.Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    @org.junit.jupiter.api.DisplayName("Performance test: 1000 getNetworkParticipant calls")
    public void testPerformanceBulkGetNetworkParticipant() {
        ServiceClient clientMock = org.mockito.Mockito.mock(ServiceClient.class);
        ServiceDefinition defMock = org.mockito.Mockito.mock(ServiceDefinition.class);
        NetworkService service = new NetworkService(defMock, clientMock);
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            Optional<NetworkParticipant> result = service.getNetworkParticipant("CODE" + i);
            assertNotNull(result);
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000);
    }

    /**
     * Concurrency test: getNetworkParticipant with 15 threads.
     */
    @Test
    public void testConcurrencyGetNetworkParticipant() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
        for (int i = 0; i < threadCount; i++) {
            final String code = "CODE" + i;
            threads[i] = new Thread(() -> {
                Optional<NetworkParticipant> result = networkService.getNetworkParticipant(code);
                if (result != null)
                    successCount.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(threadCount, successCount.get());
    }
}

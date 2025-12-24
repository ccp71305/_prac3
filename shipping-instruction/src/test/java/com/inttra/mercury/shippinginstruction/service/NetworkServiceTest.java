package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NetworkServiceTest {
    private AutoCloseable mocks;

    @BeforeEach
    public void initMocks() {
        MockitoAnnotations.initMocks(this);
    }

    @Mock
    private ServiceClient client;

    private NetworkService networkService;
    @Mock
    private ServiceDefinition serviceDefinition;

    @BeforeEach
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
        List<NetworkParticipant> multiple = Arrays.asList(new NetworkParticipant(),
                new NetworkParticipant());
        org.mockito.Mockito.when(serviceDefinition.getUri()).thenReturn("MULTI");
        org.mockito.Mockito.when(client.get(
                org.mockito.Mockito.eq("MULTI"),
                org.mockito.Mockito.any(),
                org.mockito.Mockito.any(GenericType.class)))
                .thenReturn(Optional.of(multiple));
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            networkService.getNetworkParticipant("MULTI");
        });
        assertTrue(exception.getMessage().contains("multiple NetworkParticipant"));
    }

    /**
     * Performance test: bulk getNetworkParticipant calls.
     */
    @RepeatedTest(5)
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Performance test: 1000 getNetworkParticipant calls")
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
        AtomicInteger successCount = new AtomicInteger(0);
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

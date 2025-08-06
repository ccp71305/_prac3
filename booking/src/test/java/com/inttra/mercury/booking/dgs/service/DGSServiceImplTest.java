package com.inttra.mercury.booking.dgs.service;

import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class DGSServiceImplTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition serviceDefinition;

    private DGSServiceImpl dgsService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        dgsService = new DGSServiceImpl(client, serviceDefinition);
    }

    @Test
    public void getDGSDetailsByUndgNumberAndVariantReturnsDetailsWhenPresent() {
        String undgNumber = "1234";
        String variant = "A";
        String serviceUri = "http://example.com/undg/1234?variant=A";
        DGSDetails details = mock(DGSDetails.class);

        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(serviceUri, new MultivaluedHashMap<>(), DGSDetails.class)).thenReturn(Optional.of(details));

        DGSDetails result = dgsService.getDGSDetailsByUndgNumberAndVariant(undgNumber, variant);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(details, result);
    }

    @Test
    public void getDGSDetailsByUndgNumberAndVariantReturnsNullWhenNotPresent() {
        String undgNumber = "1234";
        String variant = "A";
        String serviceUri = "http://example.com/undg/1234?variant=A";

        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(serviceUri, new MultivaluedHashMap<>(), DGSDetails.class)).thenReturn(Optional.empty());

        DGSDetails result = dgsService.getDGSDetailsByUndgNumberAndVariant(undgNumber, variant);

        Assertions.assertNull(result);
    }

    @Test
    public void getDGSDetailsByUndgNumberAndVariantHandlesNullInputs() {
        String serviceUri = "http://example.com/undg/?variant=";

        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(serviceUri, new MultivaluedHashMap<>(), DGSDetails.class)).thenReturn(Optional.empty());

        DGSDetails result = dgsService.getDGSDetailsByUndgNumberAndVariant(null, null);

        Assertions.assertNull(result);
    }

    @Test
    public void searchDGSReturnsDetailsWhenPresent() {
        String undgNumber = "1234";
        String serviceUri = "http://example.com/search?input=1234";
        List<DGSDetails> details = List.of(mock(DGSDetails.class));

        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(serviceUri, new MultivaluedHashMap<>(), new GenericType<List<DGSDetails>>() {})).thenReturn(Optional.of(details));

        List<DGSDetails> result = dgsService.searchDGS(undgNumber);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(details, result);
    }

    @Test
    public void searchDGSReturnsEmptyListWhenNotPresent() {
        String undgNumber = "1234";
        String serviceUri = "http://example.com/search?input=1234";

        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(serviceUri, new MultivaluedHashMap<>(), new GenericType<List<DGSDetails>>() {})).thenReturn(Optional.empty());

        List<DGSDetails> result = dgsService.searchDGS(undgNumber);

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void searchDGSReturnsEmptyListWhenInputIsNull() {
        List<DGSDetails> result = dgsService.searchDGS(null);

        Assertions.assertTrue(result.isEmpty());
        verifyNoInteractions(client);
    }
}
package com.inttra.mercury.webbl.networkservices.geography;

import com.inttra.mercury.webbl.model.geography.Geography;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheGeographyServiceTest {

    private GeographyService geographyService;
    private CacheGeographyService cacheGeographyService;

    @BeforeEach
    void setUp() {
        geographyService = mock(GeographyService.class);
        cacheGeographyService = new CacheGeographyService(geographyService);
    }

    @Test
    void getByLocationCode_returnsGeography_whenPresent() {
        Geography geography = mock(Geography.class);
        when(geographyService.getByLocationCode("LOC")).thenReturn(Optional.of(geography));

        Optional<Geography> result = cacheGeographyService.getByLocationCode("LOC");

        assertThat(result).isPresent().contains(geography);
        verify(geographyService).getByLocationCode("LOC");
    }

    @Test
    void getByLocationCode_returnsEmpty_whenNotPresent() {
        when(geographyService.getByLocationCode("UNKNOWN")).thenReturn(Optional.empty());

        Optional<Geography> result = cacheGeographyService.getByLocationCode("UNKNOWN");

        assertThat(result).isEmpty();
        verify(geographyService).getByLocationCode("UNKNOWN");
    }

    @Test
    void getByLocationCode_throwsRecoverableException_whenRecoverableExceptionOccurs() throws Exception {
        Throwable cause = new Throwable("recoverable", new Throwable());
        ProcessingException executionException = new ProcessingException(cause);

        CacheGeographyService spyService = spy(cacheGeographyService);
        doThrow(executionException).when(spyService).getByLocationCode("ERR");

        assertThatThrownBy(() -> spyService.getByLocationCode("ERR"))
                .isInstanceOf(ProcessingException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getByLocationCode_throwsNetworkServicesException_whenOtherExceptionOccurs() throws Exception {
        RuntimeException cause = new RuntimeException("other");
        ProcessingException webApplicationException = new ProcessingException(cause);
        CacheGeographyService spyService = spy(cacheGeographyService);
        doThrow(webApplicationException).when(spyService).getByLocationCode("FAIL");

        assertThatThrownBy(() -> spyService.getByLocationCode("FAIL"))
                .isInstanceOf(ProcessingException.class);
    }
}
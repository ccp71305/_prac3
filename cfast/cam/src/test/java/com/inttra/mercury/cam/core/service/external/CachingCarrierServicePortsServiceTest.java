package com.inttra.mercury.cam.core.service.external;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@RunWith(MockitoJUnitRunner.class)
public class CachingCarrierServicePortsServiceTest {
    @Mock
    CarrierServiceServiceClient carrierServiceServiceClient;

    @InjectMocks
    CachingCarrierServicePortsService cachingCarrierServicePortsService;

    @Test
    public void shouldCacheResults() {
        //given
        given(carrierServiceServiceClient.getPorts(10))
                .willReturn(new ArrayList<>());

        //when caching called twice
        cachingCarrierServicePortsService.getPorts(10);
        cachingCarrierServicePortsService.getPorts(10);

        //then service called once
        verify(carrierServiceServiceClient).getPorts(10);
        verifyNoMoreInteractions(carrierServiceServiceClient);
    }

    @Test
    public void shouldThrowExecException() {
        //given
        given(carrierServiceServiceClient.getPorts(10))
                .willThrow(RuntimeException.class);

        //when
        assertThatThrownBy(() -> cachingCarrierServicePortsService.getPorts(10))
            .isInstanceOf(CachingCarrierServicePortsService.UnableToGetPortsListException.class);
    }
}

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
        given(carrierServiceServiceClient.getPorts(10, "AS-AF"))
                .willReturn(new ArrayList<>());

        //when caching called twice
        cachingCarrierServicePortsService.getPorts(10, "AS-AF");
        cachingCarrierServicePortsService.getPorts(10, "AS-AF");

        //then service called once
        verify(carrierServiceServiceClient).getPorts(10, "AS-AF");
        verifyNoMoreInteractions(carrierServiceServiceClient);
    }

    @Test
    public void shouldThrowExecException() {
        //given
        given(carrierServiceServiceClient.getPorts(10, "AS-AF"))
                .willThrow(RuntimeException.class);

        //when
        assertThatThrownBy(() -> cachingCarrierServicePortsService.getPorts(10, "AS-AF"))
            .isInstanceOf(CachingCarrierServicePortsService.UnableToGetPortsListException.class);
    }
}

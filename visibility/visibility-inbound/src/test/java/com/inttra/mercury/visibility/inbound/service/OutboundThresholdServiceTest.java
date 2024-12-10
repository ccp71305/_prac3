package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdReadOnlyDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OutboundThresholdServiceTest {

    @Mock
    ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao;

    @Mock
    ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    OutboundThresholdService service;

    @BeforeEach
    void setUp() {
        service = new OutboundThresholdService(containerEventOutboundThresholdReadOnlyDao, containerEventOutboundThresholdDao);
    }

    @Test
    void getThresholds() {
        doReturn(List.of(OutboundThreshold.builder().build())).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThresholds();
        assertThat(service.getThresholds(null)).isNotEmpty();
        verify(containerEventOutboundThresholdReadOnlyDao).getOutboundThresholds();

        doReturn(null).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        assertThat(service.getThresholds(1)).isEmpty();
        verify(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());

        doReturn(OutboundThreshold.builder().build()).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        assertThat(service.getThresholds(1)).isNotEmpty();
        verify(containerEventOutboundThresholdReadOnlyDao, times(2)).getOutboundThreshold(anyInt());
    }

    @Test
    void updateOutboundThreshold() {
        OutboundThreshold outboundThreshold = new OutboundThreshold();
        outboundThreshold.setIntegrationProfileFormatId(1);
        doReturn(false).when(containerEventOutboundThresholdDao).updateOutboundThreshold(any(OutboundThreshold.class));
        assertNull(service.updateOutboundThreshold(outboundThreshold));

        doReturn(true).when(containerEventOutboundThresholdDao).updateOutboundThreshold(any(OutboundThreshold.class));
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        assertNotNull(service.updateOutboundThreshold(outboundThreshold));
    }
}
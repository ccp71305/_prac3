package com.inttra.mercury.visibility.common.persistence;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdReadOnlyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerEventOutboundThresholdReadOnlyDaoTest {

    ContainerEventOutboundThresholdReadOnlyDao dao;

    @Mock
    ContainerEventOutboundThresholdReadOnlyMapper mapper;

    @BeforeEach
    public void setup() {
        dao = new ContainerEventOutboundThresholdReadOnlyDao(mapper);
    }

    @Test
    void testGetOutboundThresholds() {
        OutboundThreshold outboundThreshold = new OutboundThreshold();
        List<OutboundThreshold> thresholds = List.of(outboundThreshold);
        doReturn(thresholds).when(mapper).getOutboundThresholds();
        assertThat(dao.getOutboundThresholds()).isEqualTo(thresholds);
        verify(mapper).getOutboundThresholds();
    }

    @Test
    void getOutboundThreshold() {
        OutboundThreshold outboundThreshold = new OutboundThreshold();
        doReturn(outboundThreshold).when(mapper).getOutboundThreshold(1);
        assertThat(dao.getOutboundThreshold(1)).isEqualTo(outboundThreshold);
        verify(mapper).getOutboundThreshold(1);
    }
}
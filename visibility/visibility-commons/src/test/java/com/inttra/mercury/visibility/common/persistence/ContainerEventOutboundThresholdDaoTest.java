package com.inttra.mercury.visibility.common.persistence;

import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContainerEventOutboundThresholdDaoTest {
    @Mock
    private ContainerEventOutboundThresholdMapper containerEventOutboundThresholdMapper;

    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    @BeforeEach
    public void setup() {
        containerEventOutboundThresholdDao = new ContainerEventOutboundThresholdDao(containerEventOutboundThresholdMapper);
    }

    @Test
    public void incrementWithoutInsert() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        when(containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes)).thenReturn(1);
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }

    @Test
    public void incrementWithInsert() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        when(containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes)).thenReturn(0);
        when(containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes)).thenReturn(1);
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }

    @Test
    public void incrementFailure() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        when(containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes)).thenReturn(0);
        when(containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes)).thenReturn(0);
        assertFalse(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }
}
package com.inttra.mercury.visibility.common.persistence;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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

    @Test
    public void testUnlockThreshold() {
        doReturn(1).when(containerEventOutboundThresholdMapper).updateOutboundThreshold(1, 1, 1L, 1L, 0);
        assertTrue(containerEventOutboundThresholdDao.unlockThreshold(1, 1, 1L, 1L));
        verify(containerEventOutboundThresholdMapper).updateOutboundThreshold(1, 1, 1L, 1L, 0);

        doReturn(2).when(containerEventOutboundThresholdMapper).updateOutboundThreshold(2, 2, 2L, 2L, 0);
        assertFalse(containerEventOutboundThresholdDao.unlockThreshold(2, 2, 2L, 2L));
        verify(containerEventOutboundThresholdMapper, times(1)).updateOutboundThreshold(2, 2, 2L, 2L, 0);
    }

    @Test
    public void testForcedUnlockThreshold() {
        doReturn(1).when(containerEventOutboundThresholdMapper).forcedUnlock(1, 1L, 1L);
        assertTrue(containerEventOutboundThresholdDao.forcedUnlockThreshold(1, 1L, 1L));
        verify(containerEventOutboundThresholdMapper).forcedUnlock(1, 1L, 1L);

        doReturn(2).when(containerEventOutboundThresholdMapper).forcedUnlock(2, 2L, 2L);
        assertFalse(containerEventOutboundThresholdDao.forcedUnlockThreshold(2, 2L, 2L));
        verify(containerEventOutboundThresholdMapper, times(1)).forcedUnlock(2, 2L, 2L);
    }

    @Test
    public void testLockThreshold() {
        doReturn(1).when(containerEventOutboundThresholdMapper).lock(1, 1L);
        assertTrue(containerEventOutboundThresholdDao.lockThreshold(1, 1L));
        verify(containerEventOutboundThresholdMapper).lock(1, 1L);

        doReturn(2).when(containerEventOutboundThresholdMapper).lock(2, 2L);
        assertFalse(containerEventOutboundThresholdDao.lockThreshold(2, 2L));
        verify(containerEventOutboundThresholdMapper).lock(2, 2L);
    }

    @Test
    public void testUUpdateOutboundThreshold() {
        OutboundThreshold outboundThreshold = new OutboundThreshold();
        doReturn(1).when(containerEventOutboundThresholdMapper).rowUpdateOutboundThreshold(any(OutboundThreshold.class));
        assertTrue(containerEventOutboundThresholdDao.updateOutboundThreshold(outboundThreshold));
        verify(containerEventOutboundThresholdMapper).rowUpdateOutboundThreshold(outboundThreshold);

        doReturn(2).when(containerEventOutboundThresholdMapper).rowUpdateOutboundThreshold(any(OutboundThreshold.class));
        assertFalse(containerEventOutboundThresholdDao.updateOutboundThreshold(outboundThreshold));
        verify(containerEventOutboundThresholdMapper, times(2)).rowUpdateOutboundThreshold(outboundThreshold);
    }
}
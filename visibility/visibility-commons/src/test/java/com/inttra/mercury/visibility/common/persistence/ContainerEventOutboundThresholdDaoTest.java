package com.inttra.mercury.visibility.common.persistence;

import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ContainerEventOutboundThresholdDaoTest {
    @Mocked
    private ContainerEventOutboundThresholdMapper containerEventOutboundThresholdMapper;

    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    @Before
    public void setup() {
        containerEventOutboundThresholdDao = new ContainerEventOutboundThresholdDao(containerEventOutboundThresholdMapper);
    }

    @Test
    public void incrementWithoutInsert() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
            result = 1;
        }};
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }

    @Test
    public void incrementWithInsert() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
            result = 0;
            containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
            result = 1;
        }};
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }

    @Test
    public void incrementFailure() {
        Integer integrationProfileFormatId = 1;
        Integer transactionsPerFile = 1;
        Integer timeLimitInMinutes = 1;
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
            result = 0;
            containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
            result = 0;
        }};
        assertFalse(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes));
    }
}
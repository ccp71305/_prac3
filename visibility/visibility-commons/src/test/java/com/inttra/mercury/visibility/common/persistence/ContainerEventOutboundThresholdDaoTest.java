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
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId);
            result = 1;
        }};
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId));
    }

    @Test
    public void incrementWithInsert() {
        Integer integrationProfileFormatId = 1;
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId);
            result = 0;
            containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId);
            result = 1;
        }};
        assertTrue(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId));
    }

    @Test
    public void incrementFailure() {
        Integer integrationProfileFormatId = 1;
        new Expectations() {{
            containerEventOutboundThresholdMapper.incrementTransactionCount(integrationProfileFormatId);
            result = 0;
            containerEventOutboundThresholdMapper.addOutboundThreshold(integrationProfileFormatId);
            result = 0;
        }};
        assertFalse(containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormatId));
    }
}
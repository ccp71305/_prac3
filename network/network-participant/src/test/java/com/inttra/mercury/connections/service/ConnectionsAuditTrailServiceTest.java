package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.persistence.ConnectionsAuditTrailDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ConnectionsAuditTrailServiceTest {

    private ConnectionsAuditTrailDao auditTrailDao;
    private ConnectionsAuditTrailService auditTrailService;

    @Before
    public void setUp() throws Exception {
        auditTrailDao = mock(ConnectionsAuditTrailDao.class);
        auditTrailService = new ConnectionsAuditTrailService(auditTrailDao);

    }

    @Test
    public void getConnectionsAuditTrail() {
        String auditTrailId = UUID.randomUUID().toString();
        when(auditTrailDao.getConnectionsAuditTrail(eq(auditTrailId), eq(Feature.LOA_UPDATES))).thenReturn(getTestConnectionsAuditTrail(auditTrailId, Feature.LOA_UPDATES));
        List<ConnectionsAuditTrail> results = auditTrailService.getConnectionsAuditTrail(auditTrailId, Feature.LOA_UPDATES);
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals(auditTrailId, results.get(0).getAuditTrailId());
        assertEquals(auditTrailId, results.get(1).getAuditTrailId());
        assertEquals(Feature.LOA_UPDATES, results.get(0).getFeature());
        assertEquals(Feature.LOA_UPDATES, results.get(1).getFeature());
    }

    private List<ConnectionsAuditTrail> getTestConnectionsAuditTrail(String auditTrailId, Feature feature) {
        return Arrays.asList(
                ConnectionsAuditTrail.builder()
                        .auditTrailId(auditTrailId)
                        .sequence(String.format(ConnectionsAuditTrail.SEQUENCE_FORMAT, feature, OffsetDateTime.now(Clock.systemUTC()).toEpochSecond(), OffsetDateTime.now(Clock.systemUTC()).getNano()))
                        .feature(feature)
                        .updates(Arrays.asList(Field.builder()
                                .name("loaRequired")
                                .displayName("LOA Required")
                                .oldValue("false")
                                .newValue("true")
                                .build()))
                        .build(),
                ConnectionsAuditTrail.builder()
                        .auditTrailId(auditTrailId)
                        .sequence(String.format(ConnectionsAuditTrail.SEQUENCE_FORMAT, feature, OffsetDateTime.now(Clock.systemUTC()).toEpochSecond(), OffsetDateTime.now(Clock.systemUTC()).getNano()))
                        .feature(feature)
                        .updates(Arrays.asList(Field.builder()
                                .name("loaRequired")
                                .displayName("LOA Required")
                                .oldValue("false")
                                .newValue("true")
                                .build()))
                        .build()
        );
    }
}
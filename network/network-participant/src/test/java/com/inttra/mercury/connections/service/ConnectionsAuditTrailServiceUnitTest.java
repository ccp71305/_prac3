package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.persistence.ConnectionsAuditTrailDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionsAuditTrailServiceUnitTest {

    @Mock
    private ConnectionsAuditTrailDao dao;

    @Mock
    private InttraPrincipal principal;

    private ConnectionsAuditTrailService service;

    @BeforeEach
    void setUp() {
        service = new ConnectionsAuditTrailService(dao);
    }

    @Test
    void testGetConnectionsAuditTrail_success() {
        ConnectionsAuditTrail trail1 = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 1000L);
        ConnectionsAuditTrail trail2 = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 2000L);
        ConnectionsAuditTrail trail3 = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 1500L);

        when(dao.getConnectionsAuditTrail(anyString(), any(Feature.class)))
                .thenReturn(Arrays.asList(trail1, trail2, trail3));

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                service.getConnectionsAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"))
        );

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(2000L, result.get(0).getKeyToSortByEpoch());
        assertEquals(1500L, result.get(1).getKeyToSortByEpoch());
        assertEquals(1000L, result.get(2).getKeyToSortByEpoch());
        verify(dao).getConnectionsAuditTrail(eq("audit1"), eq(Feature.fromCode("ConnectionRulesUpdates")));
    }

    @Test
    void testGetConnectionsAuditTrail_emptyList() {
        when(dao.getConnectionsAuditTrail(anyString(), any(Feature.class)))
                .thenReturn(Collections.emptyList());

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                service.getConnectionsAuditTrail("audit1", Feature.fromCode("LOAUpdates"))
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetConnectionsAuditTrail_nullResult() {
        when(dao.getConnectionsAuditTrail(anyString(), any(Feature.class)))
                .thenReturn(null);

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                service.getConnectionsAuditTrail("audit1", Feature.fromCode("LOAUpdates"))
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSaveWithPrincipal_success() {
        ConnectionsAuditTrail trail = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 1000L);
        trail.setUpdates(Collections.singletonList(Field.builder().name("test").displayName("Test").build()));

        when(principal.calcFullName()).thenReturn("John Doe");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenReturn(trail);

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, trail)
        );

        assertNotNull(result);
        verify(dao).save(any(ConnectionsAuditTrail.class));
    }

    @Test
    void testSaveWithPrincipal_noUpdatesShouldNotSave() {
        ConnectionsAuditTrail trail = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 1000L);
        trail.setUpdates(Collections.emptyList());

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, trail)
        );

        assertNotNull(result);
        verify(dao, never()).save(any(ConnectionsAuditTrail.class));
    }

    @Test
    void testSaveWithPrincipal_nullUpdatesShouldNotSave() {
        ConnectionsAuditTrail trail = createAuditTrail("audit1", Feature.fromCode("ConnectionRulesUpdates"), 1000L);
        trail.setUpdates(null);

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, trail)
        );

        assertNotNull(result);
        verify(dao, never()).save(any(ConnectionsAuditTrail.class));
    }

    @Test
    void testSaveWithFieldList_success() {
        Field field1 = Field.builder().name("field1").displayName("Field 1").oldValue("old1").newValue("new1").build();
        Field field2 = Field.builder().name("field2").displayName("Field 2").oldValue("old2").newValue("new2").build();
        List<Field> fields = Arrays.asList(field1, field2);

        when(principal.calcFullName()).thenReturn("Jane Smith");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, Feature.fromCode("CarrierConnectionUpdates"), fields)
        );

        assertNotNull(result);
        assertNotNull(result.getAuditTrailId());
        assertEquals(Feature.fromCode("CarrierConnectionUpdates"), result.getFeature());
        assertEquals(2, result.getUpdates().size());
        verify(dao).save(any(ConnectionsAuditTrail.class));
    }

    @Test
    void testSaveWithAuditTrailId_success() {
        String auditTrailId = "custom-audit-id";
        Field field = Field.builder().name("test").displayName("Test").build();
        List<Field> fields = Collections.singletonList(field);

        when(principal.calcFullName()).thenReturn("John Doe");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(auditTrailId, principal, Feature.fromCode("EnableConnectionRule"), fields)
        );

        assertNotNull(result);
        assertEquals(auditTrailId, result.getAuditTrailId());
        assertEquals(Feature.fromCode("EnableConnectionRule"), result.getFeature());
        verify(dao).save(any(ConnectionsAuditTrail.class));
    }

    @Test
    void testSaveWithFieldList_capturesSequenceFormat() {
        Field field = Field.builder().name("test").displayName("Test").build();
        when(principal.calcFullName()).thenReturn("John Doe");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() ->
                service.save(principal, Feature.fromCode("ConnectionRulesUpdates"), Collections.singletonList(field))
        );

        ArgumentCaptor<ConnectionsAuditTrail> captor = ArgumentCaptor.forClass(ConnectionsAuditTrail.class);
        verify(dao).save(captor.capture());

        ConnectionsAuditTrail captured = captor.getValue();
        assertNotNull(captured.getSequence());
    }

    @Test
    void testDelete_byAuditTrailIdAndSequence() {
        assertDoesNotThrow(() ->
                service.delete("audit123", "seq456")
        );

        ArgumentCaptor<ConnectionsAuditTrail> captor = ArgumentCaptor.forClass(ConnectionsAuditTrail.class);
        verify(dao).delete(captor.capture());

        ConnectionsAuditTrail captured = captor.getValue();
        assertEquals("audit123", captured.getAuditTrailId());
        assertEquals("seq456", captured.getSequence());
    }

    @Test
    void testDelete_byAuditTrail() {
        ConnectionsAuditTrail trail = createAuditTrail("audit1", Feature.fromCode("LOAUpdates"), 1000L);

        assertDoesNotThrow(() ->
                service.delete(trail)
        );

        verify(dao).delete(eq(trail));
    }

    @Test
    void testSave_setsCreatedDate() {
        Field field = Field.builder().name("test").displayName("Test").build();
        when(principal.calcFullName()).thenReturn("John Doe");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, Feature.fromCode("ConnectionRulesUpdates"), Collections.singletonList(field))
        );

        assertNotNull(result.getCreatedDate());
    }

    @Test
    void testSave_setsCreatedBy() {
        Field field = Field.builder().name("test").displayName("Test").build();
        when(principal.calcFullName()).thenReturn("Test User");
        when(dao.save(any(ConnectionsAuditTrail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConnectionsAuditTrail result = assertDoesNotThrow(() ->
                service.save(principal, Feature.fromCode("ConnectionRulesUpdates"), Collections.singletonList(field))
        );

        assertEquals("Test User", result.getCreatedBy());
    }

    @Test
    void testGetConnectionsAuditTrail_withDifferentFeatures() {
        ConnectionsAuditTrail trail = createAuditTrail("audit1", Feature.fromCode("CarrierConnectionUpdates"), 1000L);
        when(dao.getConnectionsAuditTrail(anyString(), any(Feature.class)))
                .thenReturn(Collections.singletonList(trail));

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                service.getConnectionsAuditTrail("audit1", Feature.fromCode("CarrierConnectionUpdates"))
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Feature.fromCode("CarrierConnectionUpdates"), result.get(0).getFeature());
    }

    private ConnectionsAuditTrail createAuditTrail(String auditTrailId, Feature feature, long epoch) {
        return ConnectionsAuditTrail.builder()
                .auditTrailId(auditTrailId)
                .feature(feature)
                .sequence(String.format("sequence|%d|0", epoch))
                .createdBy("Test User")
                .createdDate(OffsetDateTime.now())
                .build();
    }
}

package com.inttra.mercury.shippinginstruction.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.SaveBehavior;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.dynamodb.DynamoDBSIDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.RepeatedTest;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import java.util.concurrent.TimeUnit;

// Removed unused Duration import per test hygiene guidelines
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.spy;

/**
 * Tests for {@link SIDraftDao} covering all public methods and key branches.
 * Ensures explicit imports (no wildcard) and adheres to custom test
 * instructions.
 */
class SIDraftDaoTest {

    private DynamoDBMapper mapper;
    private DynamoDBMapperConfig config;
    private TestableSIDraftDao daoSpy;

    /**
     * Test-specific subclass allowing controlled query result injection.
     */
    static class TestableSIDraftDao extends SIDraftDao {
        private List<DynamoDBSIDraft> injectedQueryResult = new ArrayList<>();

        TestableSIDraftDao(DynamoDBMapper mapper, DynamoDBMapperConfig cfg) {
            super(mapper, cfg);
        }

        void setInjectedQueryResult(List<DynamoDBSIDraft> list) {
            this.injectedQueryResult = list;
        }

        @Override
        protected List<DynamoDBSIDraft> query(String globalSecondaryIndexName, AttributeValue hashKey,
                AttributeValue sortKey, String queryExpression) {
            return injectedQueryResult; // ignore parameters, return injected list
        }
    }

    @BeforeEach
    void setUp() {
        mapper = Mockito.mock(DynamoDBMapper.class);
        config = DynamoDBMapperConfig.DEFAULT;
        TestableSIDraftDao realDao = new TestableSIDraftDao(mapper, config);
        daoSpy = spy(realDao);
    }

    private DynamoDBSIDraft createDraft(String hashKey, String siId, String draftId) {
        SIDraft sid = new SIDraft();
        DynamoDBSIDraft d = new DynamoDBSIDraft();
        d.setHashKey(hashKey);
        d.setSiID(siId);
        d.setDraftID(draftId);
        d.setSiDraft(sid);
        return d;
    }

    @Test
    @DisplayName("Constructor initializes without nulls")
    void testConstructor() {
        assertNotNull(daoSpy);
    }

    @Test
    @DisplayName("save() returns mapped response with fields populated")
    void testSaveHappyPath() {
        DynamoDBSIDraft incoming = createDraft("GUID-1", "SI-1", "DRAFT-1");
        // The repository method save(entity) called inside dao.save(guid, sidraft)
        ArgumentCaptor<DynamoDBSIDraft> captor = ArgumentCaptor.forClass(DynamoDBSIDraft.class);
        doReturn(incoming).when(daoSpy).save(any(DynamoDBSIDraft.class));

        SIDraftResponse resp = daoSpy.save("GUID-1", (SIDraft) incoming.getSiDraft());

        assertNotNull(resp);
        assertEquals("GUID-1", resp.getSiDraftID());
        assertEquals("SI-1", resp.getSiID());
        assertEquals("DRAFT-1", resp.getDraftID());

        InOrder order = inOrder(daoSpy);
        order.verify(daoSpy).save(captor.capture());
        assertEquals("GUID-1", captor.getValue().getHashKey());
    }

    @Test
    @DisplayName("getSIDraftByID returns populated response when record exists")
    void testGetSIDraftByIDFound() {
        DynamoDBSIDraft draft = createDraft("HASH-1", "SI-XYZ", "DR-123");
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());

        SIDraftResponse resp = daoSpy.getSIDraftByID("HASH-1");
        assertNotNull(resp);
        assertEquals("HASH-1", resp.getSiDraftID());
        assertEquals("SI-XYZ", resp.getSiID());
        assertEquals("DR-123", resp.getDraftID());
    }

    @Test
    @DisplayName("getSIDraftByID returns empty response when record absent")
    void testGetSIDraftByIDNotFound() {
        doReturn(Optional.empty()).when(daoSpy).findOne(any());
        SIDraftResponse resp = daoSpy.getSIDraftByID("MISSING");
        assertNotNull(resp);
        assertNull(resp.getSiDraftID());
        assertNull(resp.getSiID());
        assertNull(resp.getDraftID());
    }

    @Test
    @DisplayName("getSIDraftByDraftID returns mapped response when query finds draft")
    void testGetSIDraftByDraftIDFound() {
        DynamoDBSIDraft draft = createDraft("HASH-2", "SI-2", "DR-2");
        List<DynamoDBSIDraft> queryResult = new ArrayList<>();
        queryResult.add(draft);

        daoSpy.setInjectedQueryResult(queryResult);
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());

        SIDraftResponse resp = daoSpy.getSIDraftByDraftID("DR-2");
        assertNotNull(resp);
        assertEquals("HASH-2", resp.getSiDraftID());
        assertEquals("SI-2", resp.getSiID());
        assertEquals("DR-2", resp.getDraftID());
    }

    @Test
    @DisplayName("getSIDraftByDraftID returns null when no drafts found")
    void testGetSIDraftByDraftIDNotFound() {
        daoSpy.setInjectedQueryResult(new ArrayList<>());
        SIDraftResponse resp = daoSpy.getSIDraftByDraftID("DR-NONE");
        assertNull(resp);
    }

    @Test
    @DisplayName("updateSIID updates siID when record exists")
    void testUpdateSIIDHappyPath() {
        DynamoDBSIDraft draft = createDraft("HASH-3", "SI-OLD", "DR-3");
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());
        doReturn(draft).when(daoSpy).save(any(DynamoDBSIDraft.class), eq(SaveBehavior.UPDATE));

        SIDraftResponse resp = daoSpy.updateSIID("HASH-3", "SI-NEW");
        assertNotNull(resp);
        assertEquals("SI-NEW", resp.getSiID());
        assertEquals("HASH-3", resp.getSiDraftID());
    }

    @Test
    @DisplayName("updateDraftID updates draftID when record exists")
    void testUpdateDraftIDHappyPath() {
        DynamoDBSIDraft draft = createDraft("HASH-4", "SI-X", "DR-OLD");
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());
        doReturn(draft).when(daoSpy).save(any(DynamoDBSIDraft.class), eq(SaveBehavior.UPDATE));

        SIDraftResponse resp = daoSpy.updateDraftID("HASH-4", "DR-NEW");
        assertNotNull(resp);
        assertEquals("DR-NEW", resp.getDraftID());
        assertEquals("HASH-4", resp.getSiDraftID());
    }

    @Test
    @DisplayName("updateSIID returns empty response when record missing")
    void testUpdateSIIDNotFoundReturnsEmpty() {
        doReturn(Optional.empty()).when(daoSpy).findOne(any());
        SIDraftResponse resp = daoSpy.updateSIID("MISSING", "SI-ID");
        assertNotNull(resp);
        assertNull(resp.getSiDraftID());
        assertNull(resp.getSiID());
        assertNull(resp.getDraftID());
    }

    @Test
    @DisplayName("updateDraftID returns empty response when record missing")
    void testUpdateDraftIDNotFoundReturnsEmpty() {
        doReturn(Optional.empty()).when(daoSpy).findOne(any());
        SIDraftResponse resp = daoSpy.updateDraftID("MISSING", "DR-ID");
        assertNotNull(resp);
        assertNull(resp.getSiDraftID());
        assertNull(resp.getSiID());
        assertNull(resp.getDraftID());
    }

    @RepeatedTest(3)
    @DisplayName("Performance: 250 saves under time threshold")
    @Timeout(value = 2)
    void testPerformanceSaves() {
        doReturn(createDraft("GUID-P", "SI-P", "DR-P")).when(daoSpy).save(any(DynamoDBSIDraft.class));
        for (int i = 0; i < 250; i++) {
            SIDraftResponse resp = daoSpy.save("GUID-P", new SIDraft());
            assertNotNull(resp.getSiDraftID());
        }
    }

    @Test
    @DisplayName("Concurrent saves produce expected count")
    @Timeout(value = 3)
    void testConcurrency() throws InterruptedException {
        final int threads = 15;
        CountDownLatch latch = new CountDownLatch(threads);
        AtomicInteger success = new AtomicInteger(0);

        doReturn(createDraft("CID", "SI-C", "DR-C")).when(daoSpy).save(any(DynamoDBSIDraft.class));

        for (int i = 0; i < threads; i++) {
            final int idx = i;
            new Thread(() -> {
                try {
                    SIDraftResponse r = daoSpy.save("CID" + idx, new SIDraft());
                    if (r.getSiDraftID() != null) {
                        success.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertEquals(threads, success.get());
    }

    @Test
    @DisplayName("findById returns Optional with matching hash key when present")
    void testFindByIdPresent() {
        DynamoDBSIDraft draft = createDraft("HASH-FIND", "SI-F", "DR-F");
        // findById internally calls findOne with a constructed builder instance; mock
        // findOne
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());
        Optional<DynamoDBSIDraft> result = daoSpy.findById("HASH-FIND");
        assertTrue(result.isPresent());
        assertEquals("HASH-FIND", result.get().getHashKey());
    }

    @Test
    @DisplayName("getSIDraftByDraftID returns null when list has element but findById empty")
    void testGetSIDraftByDraftIDIntermediateMissing() {
        DynamoDBSIDraft draft = createDraft("HASH-MISS", "SI-M", "DR-M");
        List<DynamoDBSIDraft> queryResult = new ArrayList<>();
        queryResult.add(draft);
        daoSpy.setInjectedQueryResult(queryResult);
        // Simulate record not found on secondary fetch
        doReturn(Optional.empty()).when(daoSpy).findOne(any());
        SIDraftResponse resp = daoSpy.getSIDraftByDraftID("DR-M");
        assertNull(resp); // method specified to return null when not resolvable
    }

    @Test
    @DisplayName("updateSIID returns empty response when save returns null")
    void testUpdateSIIDSaveReturnsNull() {
        DynamoDBSIDraft draft = createDraft("HASH-UPD-SI", "SI-OLD", "DR-X");
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());
        // Simulate save failure / null return path
        doReturn(null).when(daoSpy).save(any(DynamoDBSIDraft.class), eq(SaveBehavior.UPDATE));
        SIDraftResponse resp = daoSpy.updateSIID("HASH-UPD-SI", "SI-NEW");
        assertNotNull(resp); // mapResponse always returns non-null
        assertNull(resp.getSiDraftID());
        assertNull(resp.getSiID());
        assertNull(resp.getDraftID());
    }

    @Test
    @DisplayName("updateDraftID returns empty response when save returns null")
    void testUpdateDraftIDSaveReturnsNull() {
        DynamoDBSIDraft draft = createDraft("HASH-UPD-DR", "SI-Z", "DR-OLD");
        doReturn(Optional.of(draft)).when(daoSpy).findOne(any());
        doReturn(null).when(daoSpy).save(any(DynamoDBSIDraft.class), eq(SaveBehavior.UPDATE));
        SIDraftResponse resp = daoSpy.updateDraftID("HASH-UPD-DR", "DR-NEW");
        assertNotNull(resp);
        assertNull(resp.getSiDraftID());
        assertNull(resp.getSiID());
        assertNull(resp.getDraftID());
    }
}

package com.inttra.mercury.alliancepartner.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class AlliancePartnerAuditTrailTest {

    @Test
    void getAuditTrailsOnCreation_setsNonNullPreviousEntity() {
        AlliancePartner created = new AlliancePartner();
        created.setId(10);
        created.setAlliancePartnerType("Reseller");

        List<AuditTrail> trails = created.getAuditTrailsOnCreation(principal("42", "Audit User"));

        assertFalse(trails.isEmpty());
        trails.forEach(trail -> assertNotNull(trail.getPreviousEntity()));
    }

    @Test
    void getAuditTrailsOnUpdate_forPartnerTypeChange_hasAlliancePartnerTypeTrail() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setAlliancePartnerType("Reseller");

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setAlliancePartnerType("Intermediary");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Alliance Partner Type", trail.getAttributeName());
        assertEquals("Reseller", trail.getPreviousValue());
        assertEquals("Intermediary", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forAssociatedParticipantChange_recordsCollectionDiff() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setAssociatedNetworkParticipants(Arrays.asList(participant(1, 101, "NP-1")));

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setAssociatedNetworkParticipants(Arrays.asList(participant(2, 102, "NP-2")));

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertTrue(trails.stream().anyMatch(trail -> "Associated Network Participants".equals(trail.getAttributeName())));
    }

    @Test
    void getAuditTrailsOnUpdate_forNetworkParticipantChange_recordsDiff() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setNetworkParticipant(participant(1, 101, "NP-1"));

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setNetworkParticipant(participant(2, 102, "NP-2"));

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertTrue(trails.stream().anyMatch(trail -> "Network Participant".equals(trail.getAttributeName())));
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresAuditFieldOnlyChanges() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setAlliancePartnerType("Reseller");
        previous.setCreatedBy("User One");
        previous.setUpdatedBy("User One");
        previous.setCreatedOn(new Date(1_000L));
        previous.setUpdatedOn(new Date(2_000L));

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setAlliancePartnerType("Reseller");
        updated.setCreatedBy("User Two");
        updated.setUpdatedBy("User Two");
        updated.setCreatedOn(new Date(3_000L));
        updated.setUpdatedOn(new Date(4_000L));

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresAssociatedParticipantOrderingAndNulls() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setAssociatedNetworkParticipants(Arrays.asList(
                participant(1, 101, "NP-1"),
                participant(2, 102, "NP-2")));

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setAssociatedNetworkParticipants(Arrays.asList(
                null,
                participant(2, 102, "NP-2"),
                participant(1, 101, "NP-1")));

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnUpdate_forUnchangedValues_returnsNoTrails() {
        AlliancePartner previous = new AlliancePartner();
        previous.setId(10);
        previous.setAlliancePartnerType("Reseller");
        previous.setNetworkParticipant(participant(1, 101, "NP-1"));

        AlliancePartner updated = new AlliancePartner();
        updated.setId(10);
        updated.setAlliancePartnerType("Reseller");
        updated.setNetworkParticipant(participant(1, 101, "NP-1"));

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal("42", "Audit User"), updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnDeletion_setsPreviousEntityFromDeletedObject() {
        AlliancePartner deleted = new AlliancePartner();
        deleted.setId(10);
        deleted.setAlliancePartnerType("Reseller");

        List<AuditTrail> trails = deleted.getAuditTrailsOnDeletion(principal("42", "Audit User"));

        assertFalse(trails.isEmpty());
        trails.forEach(trail -> assertNotNull(trail.getPreviousEntity()));
        trails.forEach(trail -> assertEquals(10, ((AlliancePartner) trail.getPreviousEntity()).getId()));
    }

    @Test
    void summarizeByClassFields_honorsIncludedAndExcludedFields() throws Exception {
        AlliancePartner alliancePartner = new AlliancePartner();
        Method method = AlliancePartner.class.getDeclaredMethod("summarizeByClassFields", Object.class, Set.class,
                Set.class);
        method.setAccessible(true);

        String summary = (String) method.invoke(alliancePartner,
                participant(1, 101, "NP-1"),
                Collections.singleton("name"),
                Set.of("id", "name"));

        assertEquals("id=1", summary);
    }

    @Test
    void summarizeNetworkParticipant_returnsNullForNullInput() throws Exception {
        AlliancePartner alliancePartner = new AlliancePartner();
        Method method = AlliancePartner.class.getDeclaredMethod("summarizeNetworkParticipant", NetworkParticipant.class);
        method.setAccessible(true);

        Object summary = method.invoke(alliancePartner, new Object[] { null });

        assertNull(summary);
    }

    private InttraPrincipal principal(String id, String name) {
        InttraPrincipal principal = Mockito.mock(InttraPrincipal.class);
        when(principal.getId()).thenReturn(id);
        when(principal.getName()).thenReturn(name);
        return principal;
    }

    private NetworkParticipant participant(int id, int inttraCompanyId, String name) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        participant.setInttraCompanyId(inttraCompanyId);
        participant.setName(name);
        return participant;
    }
}

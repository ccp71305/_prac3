package com.inttra.mercury.commercialentity.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class CommercialEntityAuditTrailTest {

    @Test
    void getAuditTrailsOnCreation_setsNonNullPreviousEntityWhenNoPreviousObject() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(100);
        entity.setCompanyLegalName("Acme LLC");

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = entity.getAuditTrailsOnCreation(principal);

        assertFalse(trails.isEmpty());
        trails.forEach(trail -> assertNotNull(trail.getPreviousEntity()));
    }

    @Test
    void getAuditTrailsOnUpdate_setsPreviousEntityToExistingObject() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setCompanyLegalName("Old Name");

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setCompanyLegalName("New Name");

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertFalse(trails.isEmpty());
        trails.forEach(trail -> assertNotNull(trail.getPreviousEntity()));
        trails.forEach(trail -> assertEquals(100, ((CommercialEntity) trail.getPreviousEntity()).getId()));
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresCollectionReorderingAndCapturesActualCollectionChanges() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setAddresses(Arrays.asList(address("HQ", "A Street"), address("BRANCH", "B Street")));
        previous.setContacts(Arrays.asList(contact("Alice", "a@acme.com"), contact("Bob", "b@acme.com")));
        previous.setNetworkParticipants(Arrays.asList(networkParticipant(1, 101, "NP-1"), networkParticipant(2, 102, "NP-2")));
        previous.setContracts(Arrays.asList(contract(31, "C-1", "ACTIVE"), contract(32, "C-2", "ACTIVE")));

        CommercialEntity reorderedOnly = new CommercialEntity();
        reorderedOnly.setId(100);
        reorderedOnly.setAddresses(Arrays.asList(address("BRANCH", "B Street"), address("HQ", "A Street")));
        reorderedOnly.setContacts(Arrays.asList(contact("Bob", "b@acme.com"), contact("Alice", "a@acme.com")));
        reorderedOnly.setNetworkParticipants(Arrays.asList(networkParticipant(2, 102, "NP-2"), networkParticipant(1, 101, "NP-1")));
        reorderedOnly.setContracts(Arrays.asList(contract(32, "C-2", "ACTIVE"), contract(31, "C-1", "ACTIVE")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> reorderedOnlyTrails = previous.getAuditTrailsOnUpdate(principal, reorderedOnly);

        assertTrue(reorderedOnlyTrails.isEmpty());

        CommercialEntity withContractChange = new CommercialEntity();
        withContractChange.setId(100);
        withContractChange.setAddresses(reorderedOnly.getAddresses());
        withContractChange.setContacts(reorderedOnly.getContacts());
        withContractChange.setNetworkParticipants(reorderedOnly.getNetworkParticipants());
        withContractChange.setContracts(Arrays.asList(contract(32, "C-2", "ACTIVE"), contract(31, "C-1", "EXPIRED")));

        List<AuditTrail> changedTrails = previous.getAuditTrailsOnUpdate(principal, withContractChange);

        assertFalse(changedTrails.isEmpty());
        assertTrue(changedTrails.stream().anyMatch(trail -> "Contracts".equals(trail.getAttributeName())));
        AuditTrail contractsTrail = changedTrails.stream()
            .filter(trail -> "Contracts".equals(trail.getAttributeName()) && trail.getPreviousValue().startsWith("contractStatus:"))
            .findFirst()
            .orElseThrow();
        assertEquals("Contracts", contractsTrail.getAttributeName());
        assertEquals("contractStatus: ACTIVE", contractsTrail.getPreviousValue());
        assertEquals("contractStatus: EXPIRED", contractsTrail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forAddressFieldChange_includesOnlyChangedField() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setAddresses(Arrays.asList(address(10, "Billing", "123 Main Street")));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setAddresses(Arrays.asList(address(10, "Billing", "456 Updated Street")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Addresses", trail.getAttributeName());
        assertEquals("street: 123 Main Street", trail.getPreviousValue());
        assertEquals("street: 456 Updated Street", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forContactFieldChange_includesOnlyChangedField() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setContacts(Arrays.asList(contact(20, "PRIMARY", "Alice", "alice@old.com")));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setContacts(Arrays.asList(contact(20, "PRIMARY", "Alice", "alice@new.com")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Contacts", trail.getAttributeName());
        assertEquals("contactEmail: alice@old.com", trail.getPreviousValue());
        assertEquals("contactEmail: alice@new.com", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forNetworkParticipantFieldChange_includesOnlyChangedField() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setNetworkParticipants(Arrays.asList(networkParticipant(1, 101, "NP-OLD")));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setNetworkParticipants(Arrays.asList(networkParticipant(1, 101, "NP-NEW")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Network Participants", trail.getAttributeName());
        assertEquals("name: NP-OLD", trail.getPreviousValue());
        assertEquals("name: NP-NEW", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forContractFieldChange_includesOnlyChangedField() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setContracts(Arrays.asList(contract(30, "C-1", "ACTIVE")));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setContracts(Arrays.asList(contract(30, "C-1", "EXPIRED")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Contracts", trail.getAttributeName());
        assertEquals("contractStatus: ACTIVE", trail.getPreviousValue());
        assertEquals("contractStatus: EXPIRED", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forNetworkParticipantRemoval_recordsCollectionDiff() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setNetworkParticipants(Arrays.asList(networkParticipant(1, 101, "NP-1")));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setNetworkParticipants(Arrays.asList());

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Network Participants", trail.getAttributeName());
        assertTrue(trail.getPreviousValue().contains("id=1"));
        assertEquals("EMPTY", trail.getNewValue());
    }

    @Test
    void getAuditTrailsOnUpdate_forContractAddition_recordsCollectionDiff() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setContracts(Arrays.asList());

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setContracts(Arrays.asList(contract(30, "C-1", "ACTIVE")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertEquals(1, trails.size());
        AuditTrail trail = trails.get(0);
        assertEquals("Contracts", trail.getAttributeName());
        assertEquals("EMPTY", trail.getPreviousValue());
        assertTrue(trail.getNewValue().contains("contractNumber=C-1"));
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresCommercialEntityAuditFields() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setCompanyLegalName("Acme LLC");
        previous.setCreatedBy("creator-1");
        previous.setCreatedOn(new Date(1000));
        previous.setUpdatedBy("updater-1");
        previous.setUpdatedOn(new Date(2000));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setCompanyLegalName("Acme LLC");
        updated.setCreatedBy("creator-2");
        updated.setCreatedOn(new Date(3000));
        updated.setUpdatedBy("updater-2");
        updated.setUpdatedOn(new Date(4000));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresAddressAuditFields() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setAddresses(Arrays.asList(addressWithAudit(10, "Billing", "123 Main Street", "creator-1", 1000, "updater-1", 2000)));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setAddresses(Arrays.asList(addressWithAudit(10, "Billing", "123 Main Street", "creator-2", 3000, "updater-2", 4000)));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresContactAuditFields() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setContacts(Arrays.asList(contactWithAudit(20, "PRIMARY", "Alice", "alice@test.com", "creator-1", 1000, "updater-1", 2000)));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setContacts(Arrays.asList(contactWithAudit(20, "PRIMARY", "Alice", "alice@test.com", "creator-2", 3000, "updater-2", 4000)));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnUpdate_ignoresContractAuditFields() {
        CommercialEntity previous = new CommercialEntity();
        previous.setId(100);
        previous.setContracts(Arrays.asList(contractWithAudit(30, "C-1", "ACTIVE", "creator-1", 1000, "updater-1", 2000)));

        CommercialEntity updated = new CommercialEntity();
        updated.setId(100);
        updated.setContracts(Arrays.asList(contractWithAudit(30, "C-1", "ACTIVE", "creator-2", 3000, "updater-2", 4000)));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = previous.getAuditTrailsOnUpdate(principal, updated);

        assertTrue(trails.isEmpty());
    }

    @Test
    void getAuditTrailsOnDeletion_setsPreviousEntityFromDeletedObject() {
        CommercialEntity deleted = new CommercialEntity();
        deleted.setId(100);
        deleted.setCompanyLegalName("Acme LLC");

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> trails = deleted.getAuditTrailsOnDeletion(principal);

        assertFalse(trails.isEmpty());
        trails.forEach(trail -> assertNotNull(trail.getPreviousEntity()));
        trails.forEach(trail -> assertEquals(100, ((CommercialEntity) trail.getPreviousEntity()).getId()));
    }

    private InttraPrincipal principal(String id, String name) {
        InttraPrincipal principal = Mockito.mock(InttraPrincipal.class);
        when(principal.getId()).thenReturn(id);
        when(principal.getName()).thenReturn(name);
        return principal;
    }

    private CommercialEntityAddress address(String addressType, String street) {
        return address(null, addressType, street);
    }

    private CommercialEntityAddress address(Integer id, String addressType, String street) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setId(id);
        address.setAddressType(addressType);
        address.setStreet(street);
        address.setCity("City");
        address.setStateProvinceSubdivision("State");
        address.setPostalCode("12345");
        address.setCountry("US");
        address.setIsPrimary("HQ".equals(addressType));
        return address;
    }

    private CommercialEntityAddress addressWithAudit(Integer id, String addressType, String street,
            String createdBy, long createdOnEpoch, String updatedBy, long updatedOnEpoch) {
        CommercialEntityAddress address = address(id, addressType, street);
        address.setCreatedBy(createdBy);
        address.setCreatedOn(new Date(createdOnEpoch));
        address.setUpdatedBy(updatedBy);
        address.setUpdatedOn(new Date(updatedOnEpoch));
        return address;
    }

    private CommercialEntityContact contact(String name, String email) {
        return contact(null, "PRIMARY", name, email);
    }

    private CommercialEntityContact contact(Integer id, String type, String name, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(id);
        contact.setContactType(type);
        contact.setContactName(name);
        contact.setContactEmail(email);
        contact.setIsPrimary("Alice".equals(name));
        return contact;
    }

    private CommercialEntityContact contactWithAudit(Integer id, String type, String name, String email,
            String createdBy, long createdOnEpoch, String updatedBy, long updatedOnEpoch) {
        CommercialEntityContact contact = contact(id, type, name, email);
        contact.setCreatedBy(createdBy);
        contact.setCreatedOn(new Date(createdOnEpoch));
        contact.setUpdatedBy(updatedBy);
        contact.setUpdatedOn(new Date(updatedOnEpoch));
        return contact;
    }

    private NetworkParticipant networkParticipant(int id, int inttraCompanyId, String name) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        participant.setInttraCompanyId(inttraCompanyId);
        participant.setName(name);
        return participant;
    }

    private CommercialEntityContract contract(String contractNumber, String status) {
        return contract(null, contractNumber, status);
    }

    private CommercialEntityContract contract(Integer id, String contractNumber, String status) {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(id);
        contract.setContractNumber(contractNumber);
        contract.setContractName("Contract " + contractNumber);
        contract.setContractStatus(status);
        contract.setStartDate(new Date(1000));
        contract.setEndDate(new Date(2000));
        return contract;
    }

    private CommercialEntityContract contractWithAudit(Integer id, String contractNumber, String status,
            String createdBy, long createdOnEpoch, String updatedBy, long updatedOnEpoch) {
        CommercialEntityContract contract = contract(id, contractNumber, status);
        contract.setCreatedBy(createdBy);
        contract.setCreatedOn(new Date(createdOnEpoch));
        contract.setUpdatedBy(updatedBy);
        contract.setUpdatedOn(new Date(updatedOnEpoch));
        return contract;
    }
}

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
        previous.setContracts(Arrays.asList(contract("C-1", "ACTIVE"), contract("C-2", "ACTIVE")));

        CommercialEntity reorderedOnly = new CommercialEntity();
        reorderedOnly.setId(100);
        reorderedOnly.setAddresses(Arrays.asList(address("BRANCH", "B Street"), address("HQ", "A Street")));
        reorderedOnly.setContacts(Arrays.asList(contact("Bob", "b@acme.com"), contact("Alice", "a@acme.com")));
        reorderedOnly.setNetworkParticipants(Arrays.asList(networkParticipant(2, 102, "NP-2"), networkParticipant(1, 101, "NP-1")));
        reorderedOnly.setContracts(Arrays.asList(contract("C-2", "ACTIVE"), contract("C-1", "ACTIVE")));

        InttraPrincipal principal = principal("42", "Audit User");

        List<AuditTrail> reorderedOnlyTrails = previous.getAuditTrailsOnUpdate(principal, reorderedOnly);

        assertTrue(reorderedOnlyTrails.isEmpty());

        CommercialEntity withContractChange = new CommercialEntity();
        withContractChange.setId(100);
        withContractChange.setAddresses(reorderedOnly.getAddresses());
        withContractChange.setContacts(reorderedOnly.getContacts());
        withContractChange.setNetworkParticipants(reorderedOnly.getNetworkParticipants());
        withContractChange.setContracts(Arrays.asList(contract("C-2", "ACTIVE"), contract("C-1", "EXPIRED")));

        List<AuditTrail> changedTrails = previous.getAuditTrailsOnUpdate(principal, withContractChange);

        assertFalse(changedTrails.isEmpty());
        assertTrue(changedTrails.stream().anyMatch(trail -> "Contracts".equals(trail.getAttributeName())));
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
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setAddressType(addressType);
        address.setStreet(street);
        address.setCity("City");
        address.setStateProvinceSubdivision("State");
        address.setPostalCode("12345");
        address.setCountry("US");
        address.setIsPrimary("HQ".equals(addressType));
        return address;
    }

    private CommercialEntityContact contact(String name, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactType("PRIMARY");
        contact.setContactName(name);
        contact.setContactEmail(email);
        contact.setIsPrimary("Alice".equals(name));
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
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setContractNumber(contractNumber);
        contract.setContractName("Contract " + contractNumber);
        contract.setContractStatus(status);
        contract.setStartDate(new Date(1000));
        contract.setEndDate(new Date(2000));
        return contract;
    }
}

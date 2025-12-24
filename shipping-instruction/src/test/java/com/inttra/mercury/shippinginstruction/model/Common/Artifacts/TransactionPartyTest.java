package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.ContactType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PartyRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionPartyTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args constructor and builder")
    void testNoArgsAndBuilder() {
        TransactionParty party = new TransactionParty();
        assertNotNull(party);
        TransactionParty built = TransactionParty.builder()
                .partyRole("Booker")
                .partyINTTRACompanyId("INTTRA123")
                .partyAlias("Alias")
                .partyName1("Name1")
                .partyName2("Name2")
                .dunsNumber("DUNS")
                .passThroughCode("PTC")
                .address(new Address())
                .contacts(Collections.emptyList())
                .requestedDocuments(Collections.emptyList())
                .charges(Collections.emptyList())
                .partyResolvedAlias("ResolvedAlias")
                .partyScac("SCAC")
                .taxIdNumber("TAXID")
                .build();
        assertNotNull(built);
        assertEquals("Booker", built.getPartyRole());
        assertEquals("INTTRA123", built.getPartyINTTRACompanyId());
        assertEquals("Alias", built.getPartyAlias());
        assertEquals("Name1", built.getPartyName1());
        assertEquals("Name2", built.getPartyName2());
        assertEquals("DUNS", built.getDunsNumber());
        assertEquals("PTC", built.getPassThroughCode());
        assertNotNull(built.getAddress());
        assertNotNull(built.getContacts());
        assertNotNull(built.getRequestedDocuments());
        assertNotNull(built.getCharges());
        assertEquals("ResolvedAlias", built.getPartyResolvedAlias());
        assertEquals("SCAC", built.getPartyScac());
        assertEquals("TAXID", built.getTaxIdNumber());
    }

    @Test
    @DisplayName("Test partyName logic")
    void testPartyNameLogic() {
        TransactionParty party = TransactionParty.builder()
                .partyName1("First")
                .partyName2("Second")
                .build();
        assertEquals("FirstSecond", party.getPartyName());
        party.setPartyName("Explicit");
        assertEquals("Explicit", party.getPartyName());
    }

    @Test
    @DisplayName("Test addContact and addRequestedDocument")
    void testAddContactAndRequestedDocument() {
        TransactionParty party = new TransactionParty();
        Contact contact = new Contact();
        party.addContact(contact);
        assertEquals(1, party.getContacts().size());
        Document doc = new Document();
        party.addRequestedDocument(doc);
        assertEquals(1, party.getRequestedDocuments().size());
    }

    @Test
    @DisplayName("Test getInformationContacts and getPushNotificationEmailAddresses")
    void testContactHelpers() {
        Contact info = new Contact();
        info.setContactType(ContactType.InformationContact);
        Contact notif = new Contact();
        notif.setContactType(ContactType.NotificationContact);
        notif.setEmails(Arrays.asList("a@test.com", "b@test.com"));
        TransactionParty party = TransactionParty.builder()
                .contacts(Arrays.asList(info, notif))
                .build();
        List<Contact> infoContacts = party.getInformationContacts();
        assertEquals(1, infoContacts.size());
        List<String> emails = party.getPushNotificationEmailAddresses();
        assertEquals(2, emails.size());
        assertTrue(emails.contains("a@test.com"));
    }

    @Test
    @DisplayName("Test setRole and setPartyId")
    void testSetters() {
        TransactionParty party = new TransactionParty();
        party.setRole(PartyRole.Booker);
        assertEquals("Booker", party.getPartyRole());
        party.setPartyId("NEWID");
        assertEquals("NEWID", party.getPartyINTTRACompanyId());
    }

    @ParameterizedTest
    @EnumSource(PartyRole.class)
    @DisplayName("Test calcPartyRole for all PartyRole enum values")
    void testCalcPartyRoleEnum(PartyRole role) {
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role.toString());
        assertEquals(role, party.calcPartyRole());
    }

    @Test
    @DisplayName("Test calcPartyRole with invalid value returns null")
    void testCalcPartyRoleInvalid() {
        TransactionParty party = new TransactionParty();
        party.setPartyRole("INVALID");
        assertNull(party.calcPartyRole());
    }

    @Test
    @DisplayName("Test validation constraints")
    void testValidationConstraints() {
        TransactionParty party = new TransactionParty();
        party.setPartyRole("INVALID");
        party.setPartyINTTRACompanyId("A".repeat(36));
        party.setPartyAlias("B".repeat(36));
        party.setPartyName1("C".repeat(36));
        party.setPartyName2("D".repeat(36));
        party.setDunsNumber("E".repeat(36));
        party.setPassThroughCode("F".repeat(36));
        var violations = validator.validate(party);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        TransactionParty p1 = TransactionParty.builder().partyRole("Booker").partyINTTRACompanyId("ID").build();
        TransactionParty p2 = TransactionParty.builder().partyRole("Booker").partyINTTRACompanyId("ID").build();
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertTrue(p1.toString().contains("Booker"));
    }
}

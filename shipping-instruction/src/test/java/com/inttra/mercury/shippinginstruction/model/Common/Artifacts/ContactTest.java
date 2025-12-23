package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.ContactType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test for {@link Contact}.
 * Covers constructor, builder, validation, adders, and edge cases.
 */
class ContactTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args constructor and setters")
    void testNoArgsConstructorAndSetters() {
        Contact contact = new Contact();
        contact.setName("John Doe");
        contact.setContactType(ContactType.InformationContact);
        contact.setPhones(List.of("1234567890"));
        contact.setFaxes(List.of("9876543210"));
        contact.setEmails(List.of("john@example.com"));
        assertEquals("John Doe", contact.getName());
        assertEquals(ContactType.InformationContact, contact.getContactType());
        assertEquals(List.of("1234567890"), contact.getPhones());
        assertEquals(List.of("9876543210"), contact.getFaxes());
        assertEquals(List.of("john@example.com"), contact.getEmails());
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        Contact contact = new Contact(
                "Jane Doe",
                ContactType.NotificationContact,
                List.of("1111111111"),
                List.of("2222222222"),
                List.of("jane@example.com")
        );
        assertEquals("Jane Doe", contact.getName());
        assertEquals(ContactType.NotificationContact, contact.getContactType());
        assertEquals(List.of("1111111111"), contact.getPhones());
        assertEquals(List.of("2222222222"), contact.getFaxes());
        assertEquals(List.of("jane@example.com"), contact.getEmails());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        Contact contact = Contact.builder()
                .name("Builder Name")
                .contactType(ContactType.EquipmentContact)
                .phones(List.of("5555555555"))
                .faxes(List.of("6666666666"))
                .emails(List.of("builder@example.com"))
                .build();
        assertEquals("Builder Name", contact.getName());
        assertEquals(ContactType.EquipmentContact, contact.getContactType());
        assertEquals(List.of("5555555555"), contact.getPhones());
        assertEquals(List.of("6666666666"), contact.getFaxes());
        assertEquals(List.of("builder@example.com"), contact.getEmails());
    }

    @Test
    @DisplayName("Test addPhone, addFax, addEmail methods")
    void testAdders() {
        Contact contact = new Contact();
        contact.addPhone("123");
        contact.addFax("456");
        contact.addEmail("test@example.com");
        assertEquals(List.of("123"), contact.getPhones());
        assertEquals(List.of("456"), contact.getFaxes());
        assertEquals(List.of("test@example.com"), contact.getEmails());
    }

    @Test
    @DisplayName("Test validation: valid contact")
    void testValidContact() {
        Contact contact = Contact.builder()
                .name("Valid Name")
                .contactType(ContactType.AlternateContact)
                .phones(List.of("1234567890"))
                .faxes(List.of("9876543210"))
                .emails(List.of("valid@example.com"))
                .build();
        Set<ConstraintViolation<Contact>> violations = validator.validate(contact);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test validation: null name and contactType")
    void testNullNameAndContactType() {
        Contact contact = new Contact();
        Set<ConstraintViolation<Contact>> violations = validator.validate(contact);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("contactType")));
    }

    @Test
    @DisplayName("Test validation: name too long")
    void testNameTooLong() {
        String longName = "a".repeat(36);
        Contact contact = Contact.builder()
                .name(longName)
                .contactType(ContactType.ConfirmedWith)
                .build();
        Set<ConstraintViolation<Contact>> violations = validator.validate(contact);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Test validation: phones, faxes, emails max size")
    void testStringListPatternMaxSize() {
        String longString = "x".repeat(513);
        Contact contact = Contact.builder()
                .name("Test")
                .contactType(ContactType.EmergencyDangerousGoodsContact)
                .phones(List.of(longString))
                .faxes(List.of(longString))
                .emails(List.of(longString))
                .build();
        Set<ConstraintViolation<Contact>> violations = validator.validate(contact);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("phones"))
                || violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("faxes"))
                || violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("emails")));
    }

    @ParameterizedTest
    @EnumSource(ContactType.class)
    @DisplayName("Test all ContactType enum values")
    void testAllContactTypeEnumValues(ContactType type) {
        Contact contact = Contact.builder()
                .name("Enum Test")
                .contactType(type)
                .build();
        Set<ConstraintViolation<Contact>> violations = validator.validate(contact);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test edge cases: empty lists, null lists")
    void testEdgeCases() {
        Contact contact = Contact.builder()
                .name("Edge")
                .contactType(ContactType.InformationContact)
                .phones(null)
                .faxes(null)
                .emails(null)
                .build();
        assertDoesNotThrow(() -> contact.addPhone("1"));
        assertDoesNotThrow(() -> contact.addFax("2"));
        assertDoesNotThrow(() -> contact.addEmail("3"));
        assertEquals(List.of("1"), contact.getPhones());
        assertEquals(List.of("2"), contact.getFaxes());
        assertEquals(List.of("3"), contact.getEmails());
    }
}

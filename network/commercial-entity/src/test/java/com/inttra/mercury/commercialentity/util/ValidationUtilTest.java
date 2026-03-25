package com.inttra.mercury.commercialentity.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

class ValidationUtilTest {

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenAddressesIsNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Addresses cannot be null", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_normalizesAndTrims_whenValid() {
        CommercialEntityAddress billing = buildAddress("  Billing  ", true);
        billing.setStreet(" 123 Main St ");

        CommercialEntityAddress shipTo = buildAddress(" ship_to ", true);

        List<CommercialEntityAddress> addresses = Arrays.asList(billing, shipTo);

        ValidationUtil.validateAndNormalizeAddress(addresses);

        assertEquals("Billing", billing.getAddressType());
        assertEquals("Ship_To", shipTo.getAddressType());
        assertEquals("123 Main St", billing.getStreet());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenAddressElementIsNull() {
        List<CommercialEntityAddress> addresses = Arrays.asList(buildAddress("Billing", true), null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address cannot be null at index 1", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenRequiredAddressTypeMissing() {
        List<CommercialEntityAddress> addresses = List.of(buildAddress("Ship_To", true));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenAddressTypeIsInvalid() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        CommercialEntityAddress invalid = buildAddress("Warehouse", true);

        List<CommercialEntityAddress> addresses = Arrays.asList(billing, invalid);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Invalid address type at index 1: Warehouse", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenMandatoryFieldMissing() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setCity("   ");
        CommercialEntityAddress shipTo = buildAddress("Ship_To", true);

        List<CommercialEntityAddress> addresses = Arrays.asList(billing, shipTo);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'city' is mandatory at index 0", exception.getMessage());
        }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenStreetMissing() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setStreet("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'street' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenPostalCodeMissing() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setPostalCode("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'postalCode' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenCountryMissing() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setCountry("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'country' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenAddressTypeMissing() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setAddressType("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'addressType' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_normalizesWhitespaceOnlyStateToNull_whenValid() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setStateProvinceSubdivision("   ");

        ValidationUtil.validateAndNormalizeAddress(List.of(billing));

        assertEquals(null, billing.getStateProvinceSubdivision());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenStreetLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setStreet("S".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'street' must not exceed 256 characters at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenCityLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setCity("C".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'city' must not exceed 256 characters at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenStateLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setStateProvinceSubdivision("C".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'stateProvinceSubdivision' must not exceed 256 characters at index 0",
                exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenPostalCodeLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setPostalCode("P".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'postalCode' must not exceed 256 characters at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenCountryLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setCountry("U".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'country' must not exceed 256 characters at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeAddress_throwsBadRequest_whenAddressTypeLengthExceeds256() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        billing.setAddressType("B".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(List.of(billing)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Address field 'addressType' must not exceed 256 characters at index 0", exception.getMessage());
    }

        @Test
        void validateAndNormalizeContact_throwsBadRequest_whenContactsIsNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> ValidationUtil.validateAndNormalizeContact(null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contacts cannot be null", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_normalizesAndTrims_whenValid() {
        CommercialEntityContact business = buildContact("  bUsInEsS ", true, " person@acme.com ");
        business.setContactName(" Jane Doe ");

        CommercialEntityContact technical = buildContact("technical", true, "tech@acme.com");

        List<CommercialEntityContact> contacts = Arrays.asList(business, technical);

        ValidationUtil.validateAndNormalizeContact(contacts);

        assertEquals("Business", business.getContactType());
        assertEquals("Technical", technical.getContactType());
        assertEquals("person@acme.com", business.getContactEmail());
        assertEquals("Jane Doe", business.getContactName());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenContactElementIsNull() {
        List<CommercialEntityContact> contacts = Arrays.asList(buildContact("Business", true, "biz@acme.com"), null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact cannot be null at index 1", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenMandatoryFieldMissing() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        business.setContactName("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(List.of(business)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact field 'contactName' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenContactEmailMissing() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        business.setContactEmail("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(List.of(business)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact field 'contactEmail' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenContactTypeMissing() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        business.setContactType("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(List.of(business)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact field 'contactType' is mandatory at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenEmailFormatInvalid() {
        List<CommercialEntityContact> contacts = List.of(buildContact("Business", true, "bad-email"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Invalid email format at index 0: bad-email", exception.getMessage());
        }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenContactNameLengthExceeds256() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        business.setContactName("A".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(List.of(business)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact field 'contactName' must not exceed 256 characters at index 0", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenContactEmailLengthExceeds256() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        business.setContactEmail("a".repeat(251) + "@b.com");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(List.of(business)));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Contact field 'contactEmail' must not exceed 256 characters at index 0", exception.getMessage());
    }

        @Test
        void validateAndNormalizeContact_throwsBadRequest_whenContactTypeInvalid() {
        List<CommercialEntityContact> contacts = List.of(buildContact("Unknown", true, "biz@acme.com"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Invalid contact type at index 0: Unknown", exception.getMessage());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenBusinessTypeMissing() {
        List<CommercialEntityContact> contacts = List.of(buildContact("Technical", true, "tech@acme.com"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validatePrimaryAddressByType_succeeds_whenExactlyOnePrimaryPerPresentType() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        CommercialEntityAddress shipTo = buildAddress("Ship_To", true);

        ValidationUtil.validatePrimaryAddressByType(Arrays.asList(billing, shipTo));

        assertEquals("Billing", billing.getAddressType());
        assertEquals("Ship_To", shipTo.getAddressType());
    }

    @Test
    void validatePrimaryAddressByType_throwsBadRequest_whenNoPrimaryForType() {
        CommercialEntityAddress billing = buildAddress("Billing", true);
        CommercialEntityAddress shipTo = buildAddress("Ship_To", false);

        List<CommercialEntityAddress> addresses = Arrays.asList(billing, shipTo);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validatePrimaryAddressByType(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validatePrimaryAddressByType_throwsBadRequest_whenMoreThanOnePrimaryForType() {
        CommercialEntityAddress billing1 = buildAddress("Billing", true);
        CommercialEntityAddress billing2 = buildAddress("Billing", true);
        CommercialEntityAddress shipTo = buildAddress("Ship_To", true);

        List<CommercialEntityAddress> addresses = Arrays.asList(billing1, billing2, shipTo);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validatePrimaryAddressByType(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validatePrimaryContactByType_succeeds_whenExactlyOnePrimaryPerPresentType() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        CommercialEntityContact technical = buildContact("Technical", true, "tech@acme.com");

        ValidationUtil.validatePrimaryContactByType(Arrays.asList(business, technical));

        assertEquals("Business", business.getContactType());
        assertEquals("Technical", technical.getContactType());
    }

    @Test
    void validatePrimaryContactByType_throwsBadRequest_whenNoPrimaryForType() {
        CommercialEntityContact business = buildContact("Business", true, "biz@acme.com");
        CommercialEntityContact technical = buildContact("Technical", false, "tech@acme.com");

        List<CommercialEntityContact> contacts = Arrays.asList(business, technical);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validatePrimaryContactByType(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validatePrimaryContactByType_throwsBadRequest_whenMoreThanOnePrimaryForType() {
        CommercialEntityContact business1 = buildContact("Business", true, "biz1@acme.com");
        CommercialEntityContact business2 = buildContact("Business", true, "biz2@acme.com");

        List<CommercialEntityContact> contacts = Arrays.asList(business1, business2);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validatePrimaryContactByType(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    private static CommercialEntityAddress buildAddress(String type, boolean isPrimary) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet("123 Main St");
        address.setCity("Oakland");
        address.setStateProvinceSubdivision("CA");
        address.setPostalCode("94607");
        address.setCountry("US");
        address.setAddressType(type);
        address.setPrimary(isPrimary);
        return address;
    }

    private static CommercialEntityContact buildContact(String type, boolean isPrimary, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail(email);
        contact.setContactType(type);
        contact.setPrimary(isPrimary);
        return contact;
    }
}

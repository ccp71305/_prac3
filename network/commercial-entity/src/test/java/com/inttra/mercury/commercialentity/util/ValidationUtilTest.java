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
    void validateAndNormalizeAddress_throwsBadRequest_whenRequiredAddressTypeMissing() {
        List<CommercialEntityAddress> addresses = List.of(buildAddress("Billing", true));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeAddress(addresses));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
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
    void validateAndNormalizeContact_throwsBadRequest_whenEmailFormatInvalid() {
        List<CommercialEntityContact> contacts = List.of(buildContact("Business", true, "bad-email"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void validateAndNormalizeContact_throwsBadRequest_whenBusinessTypeMissing() {
        List<CommercialEntityContact> contacts = List.of(buildContact("Technical", true, "tech@acme.com"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> ValidationUtil.validateAndNormalizeContact(contacts));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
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
        address.setIsPrimary(isPrimary);
        return address;
    }

    private static CommercialEntityContact buildContact(String type, boolean isPrimary, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail(email);
        contact.setContactType(type);
        contact.setIsPrimary(isPrimary);
        return contact;
    }
}

package com.inttra.mercury.commercialentity.util;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddressType;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContactType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public final class ValidationUtil {

	private static final int MAX_ADDRESS_FIELD_LENGTH = 256;
	private static final int MAX_CONTACT_FIELD_LENGTH = 256;

	private static final Pattern GENERIC_EMAIL_PATTERN = Pattern
			.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

	private ValidationUtil() {
	}

	public static void validateAndNormalizeAddress(List<CommercialEntityAddress> addresses) {
		if (addresses == null) {
			throw new WebApplicationException("Addresses cannot be null", Response.Status.BAD_REQUEST);
		}

		for (int addressIndex = 0; addressIndex < addresses.size(); addressIndex++) {
			CommercialEntityAddress address = addresses.get(addressIndex);
			if (address == null) {
				throw new WebApplicationException("Address cannot be null at index " + addressIndex,
						Response.Status.BAD_REQUEST);
			}

			String streetValue = StringUtils.trimToNull(address.getStreet());
			String cityValue = StringUtils.trimToNull(address.getCity());
			String stateProvinceSubdivisionValue = StringUtils.trimToNull(address.getStateProvinceSubdivision());
			String postalCodeValue = StringUtils.trimToNull(address.getPostalCode());
			String countryValue = StringUtils.trimToNull(address.getCountry());
			String addressTypeValue = StringUtils.trimToNull(address.getAddressType());

			validateRequiredField(streetValue, "street", "Address", addressIndex);
			validateRequiredField(cityValue, "city", "Address", addressIndex);
			validateRequiredField(postalCodeValue, "postalCode", "Address", addressIndex);
			validateRequiredField(countryValue, "country", "Address", addressIndex);
			validateRequiredField(addressTypeValue, "addressType", "Address", addressIndex);
			validateMaxLength(streetValue, "street", "Address", addressIndex, MAX_ADDRESS_FIELD_LENGTH);
			validateMaxLength(cityValue, "city", "Address", addressIndex, MAX_ADDRESS_FIELD_LENGTH);
			validateMaxLength(stateProvinceSubdivisionValue, "stateProvinceSubdivision", "Address", addressIndex,
					MAX_ADDRESS_FIELD_LENGTH);
			validateMaxLength(postalCodeValue, "postalCode", "Address", addressIndex, MAX_ADDRESS_FIELD_LENGTH);
			validateMaxLength(countryValue, "country", "Address", addressIndex, MAX_ADDRESS_FIELD_LENGTH);
			validateMaxLength(addressTypeValue, "addressType", "Address", addressIndex, MAX_ADDRESS_FIELD_LENGTH);

			
			address.setStreet(streetValue);
			address.setCity(cityValue);
			address.setStateProvinceSubdivision(stateProvinceSubdivisionValue);
			address.setPostalCode(postalCodeValue);
			address.setCountry(countryValue);

			if (!CommercialEntityAddressType.isValid(addressTypeValue)) {
				throw new WebApplicationException(
						"Invalid address type at index " + addressIndex + ": " + addressTypeValue,
						Response.Status.BAD_REQUEST);
			}

			CommercialEntityAddressType normalizedType = CommercialEntityAddressType.fromValue(addressTypeValue);
			address.setAddressType(normalizedType.getValue());
		}

		validateRequiredAddressTypesPresent(addresses);
	}

	private static void validateRequiredAddressTypesPresent(List<CommercialEntityAddress> addresses) {
		EnumSet<CommercialEntityAddressType> presentTypes = EnumSet.noneOf(CommercialEntityAddressType.class);

		for (CommercialEntityAddress address : addresses) {
			presentTypes.add(CommercialEntityAddressType.fromValue(address.getAddressType()));
		}

		if (!presentTypes.contains(CommercialEntityAddressType.BILLING)) {
			throw new WebApplicationException(
					"Billing address is required",
					Response.Status.BAD_REQUEST);
		}
	}

	private static void validateRequiredField(String value, String fieldName, String entityName, int index) {
		if (StringUtils.isEmpty(value)) {
			throw new WebApplicationException(
					entityName + " field '" + fieldName + "' is mandatory at index " + index,
					Response.Status.BAD_REQUEST);
		}
	}

	private static void validateMaxLength(String value, String fieldName, String entityName, int index,
			int maxLength) {
		if (value != null && value.length() > maxLength) {
			throw new WebApplicationException(
					entityName + " field '" + fieldName + "' must not exceed " + maxLength + " characters at index "
							+ index,
					Response.Status.BAD_REQUEST);
		}
	}

	private static void validateEmailFormat(String email, int contactIndex) {
		if (!GENERIC_EMAIL_PATTERN.matcher(email).matches()) {
			throw new WebApplicationException(
					"Invalid email format at index " + contactIndex + ": " + email,
					Response.Status.BAD_REQUEST);
		}
	}

	public static void validateAndNormalizeContact(List<CommercialEntityContact> contacts) {
		if (contacts == null) {
			throw new WebApplicationException("Contacts cannot be null", Response.Status.BAD_REQUEST);
		}

		for (int contactIndex = 0; contactIndex < contacts.size(); contactIndex++) {
			CommercialEntityContact contact = contacts.get(contactIndex);
			if (contact == null) {
				throw new WebApplicationException("Contact cannot be null at index " + contactIndex,
						Response.Status.BAD_REQUEST);
			}

			String contactNameValue = StringUtils.trimToNull(contact.getContactName());
			String contactEmailValue = StringUtils.trimToNull(contact.getContactEmail());
			String contactTypeValue = StringUtils.trimToNull(contact.getContactType());

			validateRequiredField(contactNameValue, "contactName", "Contact", contactIndex);
			validateRequiredField(contactEmailValue, "contactEmail", "Contact", contactIndex);
			validateRequiredField(contactTypeValue, "contactType", "Contact", contactIndex);
			validateMaxLength(contactNameValue, "contactName", "Contact", contactIndex, MAX_CONTACT_FIELD_LENGTH);
			validateMaxLength(contactEmailValue, "contactEmail", "Contact", contactIndex, MAX_CONTACT_FIELD_LENGTH);
			
			validateEmailFormat(contactEmailValue, contactIndex);


			contact.setContactName(contactNameValue);
			contact.setContactEmail(contactEmailValue);

			if (!CommercialEntityContactType.isValid(contactTypeValue)) {
				throw new WebApplicationException(
						"Invalid contact type at index " + contactIndex + ": " + contactTypeValue,
						Response.Status.BAD_REQUEST);
			}

			CommercialEntityContactType normalizedType = CommercialEntityContactType.fromValue(contactTypeValue);
			contact.setContactType(normalizedType.getValue());
		}

		valideRequiredContactTypePresent(contacts);
	}

	private static void valideRequiredContactTypePresent(List<CommercialEntityContact> contacts) {
		boolean businessContactTypePresent = contacts.stream()
				.map(CommercialEntityContact::getContactType)
				.anyMatch(contactType -> CommercialEntityContactType.BUSINESS.getValue().equalsIgnoreCase(contactType));

		if (!businessContactTypePresent) {
			throw new WebApplicationException(
					"Business contact is required",
					Response.Status.BAD_REQUEST);
		}
	}

	public static void validatePrimaryAddressByType(List<CommercialEntityAddress> addresses) {
		validateAndNormalizeAddress(addresses);

		EnumSet<CommercialEntityAddressType> presentTypes = EnumSet.noneOf(CommercialEntityAddressType.class);
		EnumMap<CommercialEntityAddressType, Integer> primaryCountByType = new EnumMap<>(
				CommercialEntityAddressType.class);

		for (CommercialEntityAddress address : addresses) {
			CommercialEntityAddressType addressType = CommercialEntityAddressType.fromValue(address.getAddressType());
			presentTypes.add(addressType);

			if (address.isPrimary()) {
				int primaryCount = primaryCountByType.getOrDefault(addressType, 0);
				primaryCountByType.put(addressType, primaryCount + 1);
			}
		}

		for (CommercialEntityAddressType addressType : presentTypes) {
			int primaryCount = primaryCountByType.getOrDefault(addressType, 0);
			if (primaryCount == 0) {
				throw new WebApplicationException(
						"At least one primary address is required for type " + addressType.getValue(),
						Response.Status.BAD_REQUEST);
			}
			if (primaryCount > 1) {
				throw new WebApplicationException(
						"Only one primary address is allowed for type " + addressType.getValue(),
						Response.Status.BAD_REQUEST);
			}
		}
	}

	public static void validatePrimaryContactByType(List<CommercialEntityContact> contacts) {
		validateAndNormalizeContact(contacts);

		EnumSet<CommercialEntityContactType> presentTypes = EnumSet.noneOf(CommercialEntityContactType.class);
		EnumMap<CommercialEntityContactType, Integer> primaryCountByType = new EnumMap<>(
				CommercialEntityContactType.class);

		for (CommercialEntityContact contact : contacts) {
			CommercialEntityContactType contactType = CommercialEntityContactType.fromValue(contact.getContactType());
			presentTypes.add(contactType);

			if (contact.isPrimary()) {
				int primaryCount = primaryCountByType.getOrDefault(contactType, 0);
				primaryCountByType.put(contactType, primaryCount + 1);
			}
		}

		for (CommercialEntityContactType contactType : presentTypes) {
			int primaryCount = primaryCountByType.getOrDefault(contactType, 0);
			if (primaryCount == 0) {
				throw new WebApplicationException(
						"At least one primary contact is required for type " + contactType.getValue(),
						Response.Status.BAD_REQUEST);
			}
			if (primaryCount > 1) {
				throw new WebApplicationException(
						"Only one primary contact is allowed for type " + contactType.getValue(),
						Response.Status.BAD_REQUEST);
			}
		}
	}

}

package com.inttra.mercury.booking.validation;

import javax.validation.ConstraintViolation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

@Builder
@ToString
public class ValidationError {

	@NonNull
	@JsonIgnore
	private MessageSupport messages;

	@NonNull
	@Getter
	private String code;

	@Getter
	private String message;

	@JsonIgnore
	private String partyRole;

	@JsonIgnore
	private String partyId;

	@JsonIgnore
	private String partyAlias;

	@JsonIgnore
	private String phoneNumber;

	@JsonIgnore
	private String name;

	@JsonIgnore
	private int actualLength;

	@JsonIgnore
	private String contactName;

	@JsonIgnore
	private String emailAddress;

	@JsonIgnore
	private String faxNumber;

	@JsonIgnore
	private Integer placeOfReceipt;

	@JsonIgnore
	private Integer placeOfDelivery;

	@JsonIgnore
	private String locationType;

	@JsonIgnore
	private String identifierValue;

	@JsonIgnore
	private Exception exception;

	@JsonIgnore
	private ValidationRule rule;

	@JsonIgnore
	private ConstraintViolation<?> constraintViolation;

    public static ValidationErrorBuilder builder(MessageSupport messages, String code) {
    	return new ValidationErrorBuilder().messages(messages).code(code);
    }

    /**
     * Generate the localized error message.
     */
    public void calcMessage(Contract contract, ValidationContext context) {
    	// TODO: use the locale for the actor identified in the context
        message = messages.resolveMessage(
                code,
                MessageSupport.newELContext(
                    "input",
                    contract,
                    "context",
                    context,
                    "path",
                    constraintViolation != null ? constraintViolation.getPropertyPath() : null,
                    "value",
                    constraintViolation != null ? constraintViolation.getInvalidValue() : null,
                    "constraintDescriptor",
                    constraintViolation != null ? constraintViolation.getConstraintDescriptor() : null,
                    "actualLength",
                    actualLength,
                    "code",
                    code,
                    "emailAddress",
                    emailAddress,
                    "exception",
                    exception,
                    "faxNumber",
                    faxNumber,
                    "identifierValue",
                    identifierValue,
                    "locationType",
                    locationType,
                    "name",
                    name,
                    "partyRole",
                    partyRole,
					"partyId",
					partyId,
					"partyAlias",
					partyAlias,
                    "phoneNumber",
                    phoneNumber,
                    "PlaceOfReceipt",
                    placeOfReceipt,
                    "PlaceOfDelivery",
                    placeOfDelivery,
                    "rule",
                    rule));
    }
}

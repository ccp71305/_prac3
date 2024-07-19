package com.inttra.mercury.booking.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.*;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Payload;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@ToString
@Builder(builderMethodName = "privateBuilder")
public class ValidationError<T> implements CodedException {
	
	private static final MessageSupport friendlyNames = new MessageSupport("friendlynames");

	@NonNull
	@JsonIgnore
	private MessageSupport messages;

	@NonNull
	@JsonIgnore
	@Getter
	private String key;

	@NonNull
	@Getter
	private String code;

	@Getter
	private String message;
	
	@JsonIgnore
	private String friendlyName;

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
	@Getter
	@Setter
	private String placeOfReceiptCountryName;
	
	@JsonIgnore
	private Integer placeOfDelivery;

	@JsonIgnore
	private String placeOfDischarge;

	@JsonIgnore
	private String placeOfLoad;

	@JsonIgnore
	private String locationType;

	@JsonIgnore
	private String locationDateType;
	
	@JsonIgnore
	private int locationFunctionCode;
	
	@JsonIgnore
	private String packageType;
	
	@JsonIgnore
	private int marksAndNumberLineNumber;
	
	@JsonIgnore
	private int marksAndNumberElementNumber;
	
	@JsonIgnore
	private String datevalue;

	@JsonIgnore
	private String datevalue1;

	@JsonIgnore
	private String datevalue2;

	@JsonIgnore
	private String systemdate;

	@JsonIgnore
	@Getter
	@Setter
	private String transportsequenceNo;

	@JsonIgnore
	private String transportstage;

	@JsonIgnore
	private String identifierValue;

	@JsonIgnore
	private Exception exception;

	@JsonIgnore
	@Getter
	@Setter
	private long cargoLineNumber;
	
	@JsonIgnore
	private ValidationRule rule;

	@JsonIgnore
    private String locationname;

	@JsonIgnore
	private String equipmentSizeCodeType;

	@JsonIgnore
	@Getter
	@Setter
	private String invalidFieldName;

	@JsonIgnore
	private String invalidFieldValue;

	@JsonIgnore
	private String invalidListValue;
	
	@JsonIgnore
	@Getter
	@Setter
	private int equipmentLineNumber;
	
	@JsonIgnore
	@Getter
	@Setter
	private String requiredValues;

	@JsonIgnore
	@Getter
	private ConstraintViolation<?> constraintViolation;

	@JsonIgnore
	@Getter
	@Setter
	@Builder.Default
	private String validationType = ValidationType.ERROR.getValidationType();

	public static ValidationErrorBuilder builder(MessageSupport messages, ConstraintViolation<?> cv) {
		// message code is specified on the annotation via the "message" property or defaulted
		// message key is defaulted to the name of the annotation class
		ConstraintDescriptor<?> desc = cv.getConstraintDescriptor();
		String key = desc.getAnnotation().annotationType().getName();
		String code = calcCodeForKey(desc.getMessageTemplate());
		return privateBuilder().messages(messages).key(key).code(code).constraintViolation(cv);
	}

	private static String calcCodeForKey(String key) {
		switch (key) {
		// default keys for standard annotations
		case "{jakarta.validation.constraints.Size.message}":
		case "{jakarta.validation.constraints.Min.message}":
		case "com.inttra.mercury.booking.util.StringListPattern":
		case "com.inttra.mercury.booking.util.DoubleLengthValidator":
			return "999990";
		case "{jakarta.validation.constraints.Max.message}":
			return "777770";
		default:
			return key;
		}
	}

	public static ValidationErrorBuilder builder(MessageSupport messages, String code) {
		// message key is the same as code
		return privateBuilder().messages(messages).key(code).code(code);
	}

	public static ValidationErrorBuilder builder() {
		return privateBuilder();
	}

	/** 
	 * Generate the localized error message.
	 */
	public void calcMessage(T contract, ValidationContext context) {
		if (constraintViolation != null) {
			ConstraintDescriptor<?> constraintDescriptor = constraintViolation.getConstraintDescriptor();
			Set<Class<? extends Payload>> payload = constraintDescriptor.getPayload();
			Optional<Class<? extends Payload>> clazz = payload.stream()
					.filter(x -> MessageGenerator.class.isAssignableFrom(x))
					.findFirst();
			if (clazz.isPresent()) {
				calcMessageWithGenerator(contract, context, clazz.get());
			}
			else {
				calcMessageDefault(contract, context);
			}
		}
		else {
			// otherwise 
			calcMessageDefault(contract, context);
		}
	}

	void calcMessageWithGenerator(T contract, ValidationContext context, Class<? extends Payload> clazz) {
		try {
			MessageGenerator generator = (MessageGenerator)clazz.newInstance();
			message = generator.generateMessage(contract, context, constraintViolation);
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	String calcFriendlyName(ValidationContext context) {
		if (constraintViolation != null) {
			String propertyName = ((PathImpl)constraintViolation.getPropertyPath()).getLeafNode().getName();
			return friendlyNames.getString(propertyName, context.getLocale(), propertyName);
		}
		else {
			return null;
		}
	}

	String calcFieldName() {
        if (constraintViolation != null) {
            return ((PathImpl)constraintViolation.getPropertyPath()).getLeafNode().getName();
        }
        else {
            return null;
        }
    }

    String calcExpectedValues() {
        if (constraintViolation != null) {
            Object value = ((ConstraintViolationImpl) constraintViolation).getExpressionVariables().get("expectedValues");
            if (value != null) {
                return value.toString();
            } else {
                return null;
            }
        }
        else {
            return null;
        }
    }

	String calcListInvalidValue() {
		if (constraintViolation != null) {
			Object value = ((ConstraintViolationImpl) constraintViolation).getExpressionVariables().get("invalidValue");
			if (value != null) {
				return MessageSupport.FunctionMapperImpl.trunc(value.toString());
			} else {
				return null;
			}
		} else {
			return null;
		}
	}
	
	void calcMessageDefault(T contract, ValidationContext context) {
		message =
				messages.resolveMessage(
						key,
						MessageSupport.newELContext(
								"input",
								contract,
								"context",
								context,
								"friendlyName",
								calcFriendlyName(context),
								"constraintViolation",
								constraintViolation,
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
								"locationFunctionCode",
								locationFunctionCode,
								"packageType",
								packageType,
								"marksAndNumberLineNumber",
								marksAndNumberLineNumber,
								"marksAndNumberElementNumber",
								marksAndNumberElementNumber,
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
								"placeOfReceiptCountryName",
								placeOfReceiptCountryName,
								"PlaceOfDelivery",
								placeOfDelivery,
								"placeOfDischarge",
								placeOfDischarge,
								"placeOfLoad",
								placeOfLoad,
								"rule",
								rule,
								"locationDateType",
								locationDateType,
								"datevalue",
								datevalue,
								"datevalue1",
								datevalue1,
								"datevalue2",
								datevalue2,
								"systemdate",
								systemdate,
								"transportsequenceNo",
								transportsequenceNo,
								"transportstage",
								transportstage,
								"cargoLineNumber",
								cargoLineNumber,
						        "locationname",
						        locationname,
								"equipmentSizeCodeType",
								equipmentSizeCodeType,
								"invalidFieldName",
                                Strings.isNullOrEmpty(invalidFieldName) ? calcFieldName() : invalidFieldName ,
								"invalidFieldValue",
								invalidFieldValue,
								"invalidListValue",
								 calcListInvalidValue(),
								 "equipmentLineNumber",
								 equipmentLineNumber,
						         "expectedValues",
                                 calcExpectedValues(),
                                 "requiredValues",
                                 requiredValues,
								"validationType",
								validationType),
						context.getLocale());
	}

	public String calcDefaultMessage() {
	    return messages.resolveMessage(
            key,
            MessageSupport.newELContext(
                "constraintViolation",
                constraintViolation,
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
				"placeOfReceiptCountryName",
				placeOfReceiptCountryName,
                "PlaceOfDelivery",
                placeOfDelivery,
                "placeOfDischarge",
                placeOfDischarge,
                "placeOfLoad",
                placeOfLoad,
                "rule",
                rule,
                "locationDateType",
                locationDateType,
                "datevalue",
                datevalue,
                "datevalue1",
                datevalue1,
                "datevalue2",
                datevalue2,
                "systemdate",
                systemdate,
                "transportsequenceNo",
                transportsequenceNo,
                "transportstage",
                transportstage,
				"invalidFieldName",
				invalidFieldName,
				"invalidFieldValue",
				invalidFieldValue,
				"requiredValues",
				requiredValues,
				validationType,
				"validationType"));
    }

    public void setMessage(String message){
		this.message = message;
	}

	public static MultivaluedHashMap<String, ValidationMessage> validationErrorsToResponse(List<ValidationError> validationErrors) {
		MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>();
		for (ValidationError error: validationErrors) {
			ValidationMessage vaidationMessage = ValidationMessage.builder().
					message(error.getMessage()).
					messageType(error.getValidationType()).
					messageCode(error.getCode()).
					build();
			errors.add(error.getCode(), vaidationMessage);
		}
		return errors;
	}

	public static MultivaluedHashMap<String, String> extractErrorsOrWarnings(MultivaluedHashMap<String, ValidationMessage> errorsAndWarning, ValidationType validationType) {
		MultivaluedHashMap<String, String> outMap = new MultivaluedHashMap();
		if (errorsAndWarning != null && !errorsAndWarning.isEmpty()) {
			errorsAndWarning.forEach((x, y) -> {
				List<ValidationMessage> validationMessages;
				// Older OV's may have a null type defined in which case they are treated as errors
				if (validationType == ValidationType.ERROR) {
					validationMessages = y.stream().filter(m -> m != null && (m.getMessageType() == null || m.getMessageType().equalsIgnoreCase(validationType.getValidationType()))).collect(Collectors.toList());
				} else {
					validationMessages = y.stream().filter(m -> m != null && (m.getMessageType() != null && m.getMessageType().equalsIgnoreCase(validationType.getValidationType()))).collect(Collectors.toList());
				}
				if (!validationMessages.isEmpty()) {
					List<String> msg = validationMessages.stream().map(i -> i.getMessage()).collect(Collectors.toList());
					outMap.put(x, msg);
				}
			});
		}
		return outMap;
	}
}

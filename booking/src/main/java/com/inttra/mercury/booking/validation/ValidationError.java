package com.inttra.mercury.booking.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;
import org.hibernate.validator.internal.engine.path.PathImpl;

import javax.validation.ConstraintViolation;
import javax.validation.Payload;
import javax.validation.metadata.ConstraintDescriptor;
import java.util.Optional;
import java.util.Set;

@ToString
public class ValidationError<T> {
	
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
	private String datevalue;

	@JsonIgnore
	private String datevalue1;

	@JsonIgnore
	private String datevalue2;

	@JsonIgnore
	private String systemdate;

	@JsonIgnore
	private String transportsequenceNo;

	@JsonIgnore
	private String transportstage;

	@JsonIgnore
	private String identifierValue;

	@JsonIgnore
	private Exception exception;

	@JsonIgnore
	private long cargoLineNumber;
	
	@JsonIgnore
	private ValidationRule rule;

	@JsonIgnore
    private String locationname;

	@JsonIgnore
	@Getter
	private ConstraintViolation<?> constraintViolation;

	@java.beans.ConstructorProperties({"messages", "key", "code", "message", "friendlyName", "partyRole", "partyId", "partyAlias", "phoneNumber", "name", "actualLength", "contactName", "emailAddress", "faxNumber", "placeOfReceipt", "placeOfDelivery", "placeOfDischarge", "placeOfLoad", "locationType", "locationDateType", "datevalue", "datevalue1", "datevalue2", "systemdate", "transportsequenceNo", "transportstage", "identifierValue", "exception", "rule", "constraintViolation"})
	ValidationError(MessageSupport messages, String key, String code, String message, String friendlyName, String partyRole, String partyId, String partyAlias, String phoneNumber, String name, int actualLength, String contactName, String emailAddress, String faxNumber, Integer placeOfReceipt, Integer placeOfDelivery, String placeOfDischarge, String placeOfLoad, String locationType, String locationDateType, String datevalue, String datevalue1, String datevalue2, String systemdate, String transportsequenceNo, String transportstage, String identifierValue, Exception exception, ValidationRule rule, ConstraintViolation<?> constraintViolation) {
		this.messages = messages;
		this.key = key;
		this.code = code;
		this.message = message;
		this.friendlyName = friendlyName;
		this.partyRole = partyRole;
		this.partyId = partyId;
		this.partyAlias = partyAlias;
		this.phoneNumber = phoneNumber;
		this.name = name;
		this.actualLength = actualLength;
		this.contactName = contactName;
		this.emailAddress = emailAddress;
		this.faxNumber = faxNumber;
		this.placeOfReceipt = placeOfReceipt;
		this.placeOfDelivery = placeOfDelivery;
		this.placeOfDischarge = placeOfDischarge;
		this.placeOfLoad = placeOfLoad;
		this.locationType = locationType;
		this.locationDateType = locationDateType;
		this.datevalue = datevalue;
		this.datevalue1 = datevalue1;
		this.datevalue2 = datevalue2;
		this.systemdate = systemdate;
		this.transportsequenceNo = transportsequenceNo;
		this.transportstage = transportstage;
		this.identifierValue = identifierValue;
		this.exception = exception;
		this.rule = rule;
		this.constraintViolation = constraintViolation;
	}

	public static ValidationErrorBuilder builder(MessageSupport messages, ConstraintViolation<?> cv) {
		// message code is specified on the annotation via the "message" property or defaulted
		// message key is defaulted to the name of the annotation class
		ConstraintDescriptor<?> desc = cv.getConstraintDescriptor(); 
		String key = desc.getAnnotation().annotationType().getName();
		String code = calcCodeForKey(desc.getMessageTemplate());
		return new ValidationErrorBuilder().messages(messages).key(key).code(code).constraintViolation(cv);
	}

	private static String calcCodeForKey(String key) {
		switch (key) {
		// default keys for standard annotations
		case "{javax.validation.constraints.Size.message}":
		case "{javax.validation.constraints.Min.message}":
		case "{javax.validation.constraints.Max.message}":
		case "com.inttra.mercury.booking.util.StringListPattern" :
			return "999990";
		default:
			return key;
		}
	}

	public static ValidationErrorBuilder builder(MessageSupport messages, String code) {
		// message key is the same as code
		return new ValidationErrorBuilder().messages(messages).key(code).code(code);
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
						        locationname),
						context.getLocale());
	}

	String calcDefaultMessage(){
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
                transportstage));
    }

	public static class ValidationErrorBuilder<T> {
		private MessageSupport messages;
		private String key;
		private String code;
		private String message;
		private String friendlyName;
		private String partyRole;
		private String partyId;
		private String partyAlias;
		private String phoneNumber;
		private String name;
		private int actualLength;
		private String contactName;
		private String emailAddress;
		private String faxNumber;
		private Integer placeOfReceipt;
		private Integer placeOfDelivery;
		private String placeOfDischarge;
		private String placeOfLoad;
		private String locationType;
		private String locationDateType;
		private String datevalue;
		private String datevalue1;
		private String datevalue2;
		private String systemdate;
		private String transportsequenceNo;
		private String transportstage;
		private String identifierValue;
		private Exception exception;
		private ValidationRule rule;
		private ConstraintViolation<?> constraintViolation;

		public ValidationErrorBuilder() {
		}

		public ValidationError.ValidationErrorBuilder<T> messages(MessageSupport messages) {
			this.messages = messages;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> key(String key) {
			this.key = key;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> code(String code) {
			this.code = code;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> message(String message) {
			this.message = message;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> friendlyName(String friendlyName) {
			this.friendlyName = friendlyName;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> partyRole(String partyRole) {
			this.partyRole = partyRole;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> partyId(String partyId) {
			this.partyId = partyId;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> partyAlias(String partyAlias) {
			this.partyAlias = partyAlias;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> phoneNumber(String phoneNumber) {
			this.phoneNumber = phoneNumber;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> name(String name) {
			this.name = name;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> actualLength(int actualLength) {
			this.actualLength = actualLength;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> contactName(String contactName) {
			this.contactName = contactName;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> emailAddress(String emailAddress) {
			this.emailAddress = emailAddress;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> faxNumber(String faxNumber) {
			this.faxNumber = faxNumber;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> placeOfReceipt(Integer placeOfReceipt) {
			this.placeOfReceipt = placeOfReceipt;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> placeOfDelivery(Integer placeOfDelivery) {
			this.placeOfDelivery = placeOfDelivery;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> placeOfDischarge(String placeOfDischarge) {
			this.placeOfDischarge = placeOfDischarge;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> placeOfLoad(String placeOfLoad) {
			this.placeOfLoad = placeOfLoad;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> locationType(String locationType) {
			this.locationType = locationType;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> locationDateType(String locationDateType) {
			this.locationDateType = locationDateType;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> datevalue(String datevalue) {
			this.datevalue = datevalue;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> datevalue1(String datevalue1) {
			this.datevalue1 = datevalue1;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> datevalue2(String datevalue2) {
			this.datevalue2 = datevalue2;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> systemdate(String systemdate) {
			this.systemdate = systemdate;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> transportsequenceNo(String transportsequenceNo) {
			this.transportsequenceNo = transportsequenceNo;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> transportstage(String transportstage) {
			this.transportstage = transportstage;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> identifierValue(String identifierValue) {
			this.identifierValue = identifierValue;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> exception(Exception exception) {
			this.exception = exception;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> rule(ValidationRule rule) {
			this.rule = rule;
			return this;
		}

		public ValidationError.ValidationErrorBuilder<T> constraintViolation(ConstraintViolation<?> constraintViolation) {
			this.constraintViolation = constraintViolation;
			return this;
		}

		public ValidationError<T> build() {
			return new ValidationError<T>(messages, key, code, message, friendlyName, partyRole, partyId, partyAlias, phoneNumber, name, actualLength, contactName, emailAddress, faxNumber, placeOfReceipt, placeOfDelivery, placeOfDischarge, placeOfLoad, locationType, locationDateType, datevalue, datevalue1, datevalue2, systemdate, transportsequenceNo, transportstage, identifierValue, exception, rule, constraintViolation);
		}

		public String toString() {
			return "com.inttra.mercury.booking.validation.ValidationError.ValidationErrorBuilder(messages=" + this.messages + ", key=" + this.key + ", code=" + this.code + ", message=" + this.message + ", friendlyName=" + this.friendlyName + ", partyRole=" + this.partyRole + ", partyId=" + this.partyId + ", partyAlias=" + this.partyAlias + ", phoneNumber=" + this.phoneNumber + ", name=" + this.name + ", actualLength=" + this.actualLength + ", contactName=" + this.contactName + ", emailAddress=" + this.emailAddress + ", faxNumber=" + this.faxNumber + ", placeOfReceipt=" + this.placeOfReceipt + ", placeOfDelivery=" + this.placeOfDelivery + ", placeOfDischarge=" + this.placeOfDischarge + ", placeOfLoad=" + this.placeOfLoad + ", locationType=" + this.locationType + ", locationDateType=" + this.locationDateType + ", datevalue=" + this.datevalue + ", datevalue1=" + this.datevalue1 + ", datevalue2=" + this.datevalue2 + ", systemdate=" + this.systemdate + ", transportsequenceNo=" + this.transportsequenceNo + ", transportstage=" + this.transportstage + ", identifierValue=" + this.identifierValue + ", exception=" + this.exception + ", rule=" + this.rule + ", constraintViolation=" + this.constraintViolation + ")";
		}
	}
}

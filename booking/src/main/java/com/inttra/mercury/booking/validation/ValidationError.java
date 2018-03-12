package com.inttra.mercury.booking.validation;

import java.util.Optional;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Payload;
import javax.validation.metadata.ConstraintDescriptor;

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
  @JsonIgnore
  @Getter
  private String key;
  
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
  private Integer transportsequenceNo;

  @JsonIgnore
  private String transportstage;

  @JsonIgnore
  private String identifierValue;

  @JsonIgnore
  private Exception exception;

  @JsonIgnore
  private ValidationRule rule;

  @JsonIgnore
  @Getter
  private ConstraintViolation<?> constraintViolation;
  
  public static ValidationErrorBuilder builder(MessageSupport messages, ConstraintViolation<?> cv) {
	  // message code is specified on the annotation via the "message" property
	  // message key is defaulted to the name of the annotation class
	  String key = cv.getConstraintDescriptor().getAnnotation().annotationType().getName();
	  return new ValidationErrorBuilder().messages(messages).key(key).code(cv.getMessage()).constraintViolation(cv);
  }
  
  public static ValidationErrorBuilder builder(MessageSupport messages, String code) {
	  // message key is the same as code
	  return new ValidationErrorBuilder().messages(messages).key(code).code(code);
  }
  
  /** 
   * Generate the localized error message.
   */
  public void calcMessage(Contract contract, ValidationContext context) {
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
  
  void calcMessageWithGenerator(Contract contract, ValidationContext context, Class<? extends Payload> clazz) {
	  try {
		  MessageGenerator generator = (MessageGenerator)clazz.newInstance();
		  message = generator.generateMessage(contract, context, constraintViolation);
	  }
	  catch (Exception e) {
		  throw new RuntimeException(e);
	  }
  }
  
  void calcMessageDefault(Contract contract, ValidationContext context) {
    message =
        messages.resolveMessage(
            key,
            MessageSupport.newELContext(
                "input",
                contract,
                "context",
                context,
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
                transportstage),
            context.getLocale());
  }
}

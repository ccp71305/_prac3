package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.MultivaluedHashMap;

import org.apache.commons.lang3.StringUtils;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StructuralValidationException extends RuntimeException {

    public static final String ANNOTATION_JSON = "Annotations";
    public static final String CODE = "code";
    public static final String VALUE = "value";

    private String annotations;
    private List<ValidationError> validationErrors;
    private Contract contract;
    ObjectMapper mapper;

    public StructuralValidationException(String s, String annotations, List<ValidationError> validationErrors, Contract contract){
        super(s);
        this.annotations = annotations;
        this.validationErrors = validationErrors;
        this.contract = contract;
        mapper = new ObjectMapper();
    }

    public MultivaluedHashMap<String, ValidationMessage> parseErrors() {

        MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>();
        
        if (!StringUtils.isBlank(annotations)) {
            try {
                Map<String, JsonNode> annotationMap = mapper.readValue(this.annotations, new TypeReference<Map<String, JsonNode>>() {});
                if (annotationMap.get(ANNOTATION_JSON) != null && annotationMap.get(ANNOTATION_JSON).isArray()) {
                    for (JsonNode node : annotationMap.get(ANNOTATION_JSON)) {
                        ValidationMessage vaidationMessage = ValidationMessage.builder().
                                message(node.get(VALUE).asText()).
                                messageType(ValidationType.ERROR.getValidationType()).
                                messageCode(node.get(CODE).asText()).
                                build();
                        errors.add(node.get(CODE).asText(), vaidationMessage);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        if (validationErrors != null) {
            for (ValidationError error: validationErrors) {
                ValidationMessage vaidationMessage = ValidationMessage.builder().
                        message(error.getMessage()).
                        messageType(error.getValidationType()).
                        messageCode(error.getCode()).
                        build();
                errors.add(error.getCode(), vaidationMessage);
            }
        }

        return errors;
    }
    
}


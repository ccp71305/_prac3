package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.model.Contract;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class StructuralValidationException extends RuntimeException {

    private static final String ANNOTATION_JSON = "Annotations";
    private static final String CODE = "code";
    private static final String VALUE = "value";

    private String annotations;
    private Contract contract;
    ObjectMapper mapper;

    public StructuralValidationException(String s, String annotations, Contract contract){
        super(s);
        this.annotations = annotations;
        this.contract = contract;
        mapper = new ObjectMapper();
    }

    public MultivaluedHashMap<String, String> parseErrors() {

        try {
            Map<String, JsonNode> annotationMap = mapper.readValue(this.annotations, new TypeReference<Map<String, JsonNode>>() {
            });

            MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>();
            if (annotationMap.get(ANNOTATION_JSON) != null && annotationMap.get(ANNOTATION_JSON).isArray()) {
                for (JsonNode node : annotationMap.get(ANNOTATION_JSON)) {
                    errors.putSingle(node.get(CODE).asText(), node.get(VALUE).asText());
                }
            }
            return errors;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}


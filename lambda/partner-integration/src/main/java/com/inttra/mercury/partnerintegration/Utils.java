package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.google.common.base.Strings;

import java.io.IOException;
import java.util.Date;

public class Utils {

    public static String genEnv(String keyName) {
        String value = System.getenv(keyName);
        if(Strings.isNullOrEmpty(value)) {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", keyName));
        }
        return value;
    }

    public static String ssmParameterlookup(String parameterName) {
        if (StringUtils.isNullOrEmpty(parameterName)) {
            throw new IllegalArgumentException("AWS Parameter Store managed variable cannot be blank");
        }

        GetParametersResult parametersResult = AWSSimpleSystemsManagementClientBuilder.defaultClient().
            getParameters(new GetParametersRequest().withNames(parameterName).withWithDecryption(true));

        if (parametersResult != null && parametersResult.getInvalidParameters() != null && !parametersResult.getInvalidParameters().isEmpty()) {
            throw new IllegalArgumentException("Invalid parameters requested from AWS Parameter Store: " + parametersResult.getInvalidParameters());
        }
        return parametersResult.getParameters().stream().map(Parameter::getValue).findFirst().orElse(null);
    }

    public static ObjectMapper newObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        return objectMapper;
    }

    public static final <E> E fromJson(ObjectMapper om, String s, Class<E> clazz) {
        try {
            return om.readValue(s, clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static class LongDateDeserializer extends StdDeserializer<Date> {

        private static final long serialVersionUID = 1L;

        public LongDateDeserializer() {
            this(null);
        }

        public LongDateDeserializer(Class<Date> clazz) {
            super(clazz);
        }

        @Override
        public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            int currentTokenId = p.getCurrentTokenId();
            switch (currentTokenId) {
                case JsonTokenId.ID_NUMBER_INT:
                    return new Date(Long.parseLong(p.getText()));
                case JsonTokenId.ID_NUMBER_FLOAT:
                    return new Date(new Double(p.getText()).longValue());
                default:
                    return null;
            }
        }


    }
}

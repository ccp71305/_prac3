package com.inttra.mercury.sifeed.outprocessor.support;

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
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.util.CJAXBContextFactory;
import lombok.extern.slf4j.Slf4j;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Date;

@Slf4j
public class Utils {

    private static final String CLIENT_ID_STR = "clientId";
    private static final String CLIENT_SECRET_PATH_STR = "clientSecretPath";
    private static final String AUTH_SERVICE_URI = "authServiceUri";
    private static final String BOOKING_SERVICE_URI = "bookingServiceUri";


    public static String getEnv(String keyName) {
        String value = System.getenv(keyName);
        if (Strings.isNullOrEmpty(value)) {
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

    public static final String toJson(ObjectMapper om, Object o) {
        try {
            return om.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Marshal annotated object.
     *
     * @param annotatedObject the annotated object
     * @return the string
     * @throws EException the e exception
     */
    public static String marshalAnnotatedObject(Object annotatedObject) throws EException {
        log.debug("[Method Entry][marshalAnnotatedObject]");

        Boolean formatOutput = true;
        Boolean excludeXmlDeclaration = true;
        long start = 0;
        long end = 0;
        StringWriter payloadWriter = new StringWriter();
        String payload = null;
        JAXBContext context;
        Marshaller marshaller;

        start = System.currentTimeMillis();
        try {
            context = CJAXBContextFactory.getPartnerIntJAXBContext();
            end = System.currentTimeMillis();
            log.debug("JAXBContext Marshaller takes " + (end - start) + " milliseconds ");

            marshaller = context.createMarshaller();
            if (Boolean.TRUE.equals(excludeXmlDeclaration)) {
                marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            }
            if (Boolean.TRUE.equals(formatOutput)) {
                marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            }

            //QC - Encoding declaration is specified explicitly
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");

            start = System.currentTimeMillis();
            marshaller.marshal(annotatedObject, payloadWriter);
            payload = payloadWriter.toString();
            end = System.currentTimeMillis();
        } catch (JAXBException e) {
            log.error("XML Creation failed" + e.getMessage());
        }

        log.debug("Payload generated \n" + payload);
        log.debug("generating partner payload takes " + (end - start) + " milliseconds ");
        log.debug("[Method Entry][marshalAnnotatedObject]");

        return payload;
    }


    public static <T> T unmarshalPayloadToObject(String xml, Class<T> annotatedClass, String packageName) throws Exception {
        long start = 0;
        long end = 0;
        T marshalledObject = null;
        StringReader reader = new StringReader(xml);
        start = System.currentTimeMillis();
        JAXBContext context;
        try {
            context = CJAXBContextFactory.getJAXBContext(packageName);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            marshalledObject = annotatedClass.cast(unmarshaller.unmarshal(reader));
            end = System.currentTimeMillis();
        } catch (JAXBException e) {
            // TODO Auto-generated catch block
            throw new ERuntime.EInvalidMessageException("Error in unmarshalling xml");

        }// JAXBContext.newInstance("com.inttra.mercury.common.schema.bkws.validate.v1");

        log.debug("Partner integrator JAXBContext UnMarshaller takes " + (end - start) + " milliseconds ");

        return marshalledObject;
    }

    /*
    public static Authorizer getAuthorizer() throws IOException {
        return new Authorizer(getAuthServiceUri() + "/auth", getClientId(), getClientSecret());
    }
    */

    public static String getClientId() {
        return getEnv(CLIENT_ID_STR);
    }

    public static String getClientSecret() {
        return ssmParameterlookup(getEnv(CLIENT_SECRET_PATH_STR));
    }

    public static String getAuthServiceUri() {
        return getEnv(AUTH_SERVICE_URI);
    }

    public static String getBookingServiceUri() {
        return getEnv(BOOKING_SERVICE_URI);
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
                    return new Date(Double.valueOf(p.getText()).longValue());
                default:
                    return null;
            }
        }
    }


}

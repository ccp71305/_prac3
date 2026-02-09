package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Date;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Collections;

public class UtilsTest {

    public static class DateDto {
        public Date when;
    }

    private Class<?> loadProdUtils() throws Exception {
        File mainClasses = new File("target/classes");
        Assertions.assertTrue(mainClasses.exists(), "target/classes should exist");
        URL url = mainClasses.toURI().toURL();
        ClassLoader parent = Thread.currentThread().getContextClassLoader();
        class ChildFirstClassLoader extends URLClassLoader {
            public ChildFirstClassLoader(URL[] urls, ClassLoader parent) { super(urls, parent); }
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                synchronized (getClassLoadingLock(name)) {
                    Class<?> c = findLoadedClass(name);
                    if (c == null) {
                        try { c = findClass(name); } catch (ClassNotFoundException ignore) {}
                    }
                    if (c == null) {
                        c = getParent().loadClass(name);
                    }
                    if (resolve) { resolveClass(c); }
                    return c;
                }
            }
        }
        ClassLoader cl = new ChildFirstClassLoader(new URL[]{url}, parent);
        return Class.forName("com.inttra.mercury.partnerintegration.Utils", true, cl);
    }

    @Test
    public void testNewObjectMapper_caseInsensitive_and_roundTrip() throws Exception {
        Class<?> utilsClass = loadProdUtils();
        Method newObjectMapper = utilsClass.getMethod("newObjectMapper");
        ObjectMapper om = (ObjectMapper) newObjectMapper.invoke(null);

        String json = "{ \"Message\": \"hello\", \"MessageId\": \"id-1\" }";
        Method fromJson = utilsClass.getMethod("fromJson", ObjectMapper.class, String.class, Class.class);
        SNSEvent.SNS sns = (SNSEvent.SNS) fromJson.invoke(null, om, json, SNSEvent.SNS.class);
        Assertions.assertEquals("hello", sns.getMessage());
        Assertions.assertEquals("id-1", sns.getMessageId());

        sns.setMessage("world");
        sns.setMessageId("id-2");
        Method toJson = utilsClass.getMethod("toJson", ObjectMapper.class, Object.class);
        String out = (String) toJson.invoke(null, om, sns);
        SNSEvent.SNS round = (SNSEvent.SNS) fromJson.invoke(null, om, out, SNSEvent.SNS.class);
        Assertions.assertEquals("world", round.getMessage());
        Assertions.assertEquals("id-2", round.getMessageId());
    }

    @Test
    public void testLongDateDeserializer_directInvocation() throws Exception {
        Class<?> utilsClass = loadProdUtils();
        Class<?>[] inner = utilsClass.getDeclaredClasses();
        Class<?> ldd = null;
        for (Class<?> c : inner) {
            if (c.getSimpleName().equals("LongDateDeserializer")) {
                ldd = c; break;
            }
        }
        Assertions.assertNotNull(ldd);
        Object deserializer = ldd.getConstructor().newInstance();
        Method deserialize = ldd.getMethod("deserialize", JsonParser.class, com.fasterxml.jackson.databind.DeserializationContext.class);

        JsonFactory jf = new ObjectMapper().getFactory();

        JsonParser p1 = jf.createParser("1000");
        p1.nextToken();
        Date d1 = (Date) deserialize.invoke(deserializer, p1, null);
        Assertions.assertEquals(new Date(1000L), d1);

        JsonParser p2 = jf.createParser("1000.5");
        p2.nextToken();
        Date d2 = (Date) deserialize.invoke(deserializer, p2, null);
        Assertions.assertEquals(new Date(1000L), d2);

        JsonParser p3 = jf.createParser("\"not-a-number\"");
        p3.nextToken();
        Date d3 = (Date) deserialize.invoke(deserializer, p3, null);
        Assertions.assertNull(d3);
    }

    @Test
    public void testSsmBlankThrows() throws Exception {
        Class<?> utilsClass = loadProdUtils();
        Method ssm = utilsClass.getMethod("ssmParameterlookup", String.class);
        try {
            ssm.invoke(null, "");
            Assertions.fail("Expected IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testGetEnv_andUris_missingThrow() throws Exception {
        Class<?> utilsClass = loadProdUtils();
        Method getEnv = utilsClass.getMethod("getEnv", String.class);
        try {
            getEnv.invoke(null, "__missing_env_key__");
            Assertions.fail("Expected IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }

        Method getClientId = utilsClass.getMethod("getClientId");
        try {
            getClientId.invoke(null);
            Assertions.fail("Expected IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }

        Method getAuthServiceUri = utilsClass.getMethod("getAuthServiceUri");
        try {
            getAuthServiceUri.invoke(null);
            Assertions.fail("Expected IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }

        Method getBookingServiceUri = utilsClass.getMethod("getBookingServiceUri");
        try {
            getBookingServiceUri.invoke(null);
            Assertions.fail("Expected IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testGetAuthorizer_missingEnvThrows() throws Exception {
        Class<?> utilsClass = loadProdUtils();
        Method getAuthorizer = utilsClass.getMethod("getAuthorizer");
        try {
            getAuthorizer.invoke(null);
            Assertions.fail("Expected IllegalArgumentException due to missing env");
        } catch (InvocationTargetException ite) {
            Assertions.assertTrue(ite.getTargetException() instanceof IllegalArgumentException);
        }
    }

        @Test
    public void testSsmParameterLookup_invalidParametersThrows() {
        try (MockedStatic<AWSSimpleSystemsManagementClientBuilder> mocked = Mockito.mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            AWSSimpleSystemsManagement ssm = Mockito.mock(AWSSimpleSystemsManagement.class);
            mocked.when(AWSSimpleSystemsManagementClientBuilder::defaultClient).thenReturn(ssm);

            GetParametersResult res = new GetParametersResult();
            res.setInvalidParameters(Collections.singletonList("invalid"));
            Mockito.when(ssm.getParameters(Mockito.any(GetParametersRequest.class))).thenReturn(res);

            try {
                Utils.ssmParameterlookup("invalid");
                Assertions.fail("Expected IllegalArgumentException");
            } catch (IllegalArgumentException expected) {
                // expected
            }
        }
    }

    @Test
    public void testSsmParameterLookup_returnsFirstValue() {
        try (MockedStatic<AWSSimpleSystemsManagementClientBuilder> mocked = Mockito.mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            AWSSimpleSystemsManagement ssm = Mockito.mock(AWSSimpleSystemsManagement.class);
            mocked.when(AWSSimpleSystemsManagementClientBuilder::defaultClient).thenReturn(ssm);

            GetParametersResult res = new GetParametersResult();
            Parameter p = new Parameter();
            p.setName("name");
            p.setValue("test-secret-value");
            res.setParameters(Collections.singletonList(p));
            Mockito.when(ssm.getParameters(Mockito.any(GetParametersRequest.class))).thenReturn(res);

            String out = Utils.ssmParameterlookup("name");
            Assertions.assertEquals("test-secret-value", out);
        }
    }

    @Test
    public void testSsmParameterLookup_returnsNullWhenNoParams() {
        try (MockedStatic<AWSSimpleSystemsManagementClientBuilder> mocked = Mockito.mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            AWSSimpleSystemsManagement ssm = Mockito.mock(AWSSimpleSystemsManagement.class);
            mocked.when(AWSSimpleSystemsManagementClientBuilder::defaultClient).thenReturn(ssm);

            GetParametersResult res = new GetParametersResult();
            res.setParameters(Collections.emptyList());
            Mockito.when(ssm.getParameters(Mockito.any(GetParametersRequest.class))).thenReturn(res);

            String out = Utils.ssmParameterlookup("name");
            Assertions.assertNull(out);
        }
    }
}

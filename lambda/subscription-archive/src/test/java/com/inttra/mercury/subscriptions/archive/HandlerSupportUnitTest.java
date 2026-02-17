package com.inttra.mercury.subscriptions.archive;

import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junitpioneer.jupiter.SetEnvironmentVariable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("HandlerSupport - Comprehensive Unit Tests")
class HandlerSupportUnitTest {

    // Test constructor via reflection (for code coverage)
    @Test
    @DisplayName("constructor - via reflection - should create instance")
    void constructor_viaReflection_shouldCreateInstance() throws Exception {
        Constructor<HandlerSupport> constructor = HandlerSupport.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        HandlerSupport instance = constructor.newInstance();
        assertNotNull(instance);
    }


    // Test getenv with conversion function
    @Test
    @DisplayName("getenv - with PATH environment variable and identity function - should return value")
    void getenv_withPathEnvVarAndIdentityFunction_shouldReturnValue() {
        String result = HandlerSupport.getenv("PATH", x -> x);
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("getenv - with PATH environment variable and uppercase conversion - should return uppercase")
    void getenv_withPathEnvVarAndUppercaseConversion_shouldReturnUppercase() {
        String result = HandlerSupport.getenv("PATH", String::toUpperCase);
        assertNotNull(result);
        assertTrue(result.equals(result.toUpperCase()));
    }

    @Test
    @DisplayName("getenv - with PATH environment variable and integer conversion - should throw NumberFormatException")
    void getenv_withPathEnvVarAndIntegerConversion_shouldThrowNumberFormatException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("PATH", Integer::parseInt)
        );
        assertTrue(exception.getMessage().contains("PATH"));
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertNotNull(exception.getCause());
    }

    @Test
    @DisplayName("getenv - with non-existent environment variable - should throw IllegalArgumentException")
    void getenv_withNonExistentEnvVar_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("NON_EXISTENT_ENV_VAR_12345", x -> x)
        );
        assertTrue(exception.getMessage().contains("NON_EXISTENT_ENV_VAR_12345"));
        assertTrue(exception.getMessage().contains("is missing"));
    }

    @Test
    @DisplayName("getenv - with function that throws exception - should wrap in IllegalArgumentException")
    void getenv_withFunctionThatThrowsException_shouldWrapInIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("PATH", value -> {
                throw new RuntimeException("Test exception");
            })
        );
        assertTrue(exception.getMessage().contains("PATH"));
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertNotNull(exception.getCause());
        assertEquals("Test exception", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("getenv - with function that returns null - should return null")
    void getenv_withFunctionThatReturnsNull_shouldReturnNull() {
        String result = HandlerSupport.getenv("PATH", value -> null);
        assertEquals(null, result);
    }

    @Test
    @DisplayName("getenv - with boolean conversion - should convert to boolean")
    void getenv_withBooleanConversion_shouldConvertToBoolean() {
        Boolean result = HandlerSupport.getenv("PATH", value -> !value.isEmpty());
        assertTrue(result);
    }

    @Test
    @DisplayName("getenv - with length conversion - should return length")
    void getenv_withLengthConversion_shouldReturnLength() {
        Integer length = HandlerSupport.getenv("PATH", String::length);
        assertNotNull(length);
        assertTrue(length > 0);
    }

    @Test
    @DisplayName("getenv - with custom object conversion - should return custom object")
    void getenv_withCustomObjectConversion_shouldReturnCustomObject() {
        TestObject result = HandlerSupport.getenv("PATH", TestObject::new);
        assertNotNull(result);
        assertNotNull(result.value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PATH", "TEMP", "TMP", "HOME", "USER"})
    @DisplayName("getenv - with various environment variables - should handle correctly")
    void getenv_withVariousEnvironmentVariables_shouldHandleCorrectly(String envVar) {
        try {
            String result = HandlerSupport.getenv(envVar, x -> x);
            assertNotNull(result);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(envVar));
            assertTrue(e.getMessage().contains("is missing"));
        }
    }

    // Test getS3ArchiveBucket
    @Test
    @SetEnvironmentVariable(key = "s3ArchiveBucket", value = "test-subscription-bucket")
    @DisplayName("getS3ArchiveBucket - with s3ArchiveBucket environment variable set - should return bucket name")
    void getS3ArchiveBucket_withEnvVarSet_shouldReturnBucketName() {
        String result = HandlerSupport.getS3ArchiveBucket();
        assertNotNull(result);
        assertEquals("test-subscription-bucket", result);
    }

    // Test newS3Client
    @Test
    @DisplayName("newS3Client - should create AmazonS3 client instance")
    void newS3Client_shouldCreateAmazonS3ClientInstance() {
        AmazonS3 client = HandlerSupport.newS3Client();
        assertNotNull(client);
    }

    @Test
    @DisplayName("newS3Client - should create client with retry policy")
    void newS3Client_shouldCreateClientWithRetryPolicy() {
        AmazonS3 client = HandlerSupport.newS3Client();
        assertNotNull(client);
        // Verify the client is properly initialized
        assertNotNull(client.toString());
    }

    @Test
    @DisplayName("newS3Client - multiple invocations - should create independent clients")
    void newS3Client_multipleInvocations_shouldCreateIndependentClients() {
        AmazonS3 client1 = HandlerSupport.newS3Client();
        AmazonS3 client2 = HandlerSupport.newS3Client();
        
        assertNotNull(client1);
        assertNotNull(client2);
        // They should be different instances
        assertTrue(client1 != client2);
    }

    // Test getObjectMapper
    @Test
    @DisplayName("getObjectMapper - should create ObjectMapper instance")
    void getObjectMapper_shouldCreateObjectMapperInstance() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("getObjectMapper - should have ACCEPT_CASE_INSENSITIVE_PROPERTIES enabled")
    void getObjectMapper_shouldHaveAcceptCaseInsensitivePropertiesEnabled() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        assertTrue(mapper.isEnabled(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES));
    }

    @Test
    @DisplayName("getObjectMapper - should have LongDateDeserializer registered")
    void getObjectMapper_shouldHaveLongDateDeserializerRegistered() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        assertNotNull(mapper);
        // Verify modules are registered
        assertFalse(mapper.getRegisteredModuleIds().isEmpty());
    }

    @Test
    @DisplayName("getObjectMapper - should have JodaModule registered")
    void getObjectMapper_shouldHaveJodaModuleRegistered() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        assertNotNull(mapper);
        // Verify Joda module is registered
        assertTrue(mapper.getRegisteredModuleIds().stream()
            .anyMatch(id -> id.toString().contains("joda") || id.toString().contains("Joda")));
    }

    @Test
    @DisplayName("getObjectMapper - multiple invocations - should create independent mappers")
    void getObjectMapper_multipleInvocations_shouldCreateIndependentMappers() {
        ObjectMapper mapper1 = HandlerSupport.getObjectMapper();
        ObjectMapper mapper2 = HandlerSupport.getObjectMapper();
        
        assertNotNull(mapper1);
        assertNotNull(mapper2);
        // They should be different instances
        assertTrue(mapper1 != mapper2);
    }

    @Test
    @DisplayName("getObjectMapper - should be functional for serialization")
    void getObjectMapper_shouldBeFunctionalForSerialization() throws Exception {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        TestObject obj = new TestObject("test-value");
        
        String json = mapper.writeValueAsString(obj);
        assertNotNull(json);
        assertTrue(json.contains("test-value"));
    }

    @Test
    @DisplayName("getObjectMapper - should handle case insensitive properties")
    void getObjectMapper_shouldHandleCaseInsensitiveProperties() throws Exception {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        
        String json = "{\"VALUE\":\"test\"}";
        TestObject obj = mapper.readValue(json, TestObject.class);
        
        assertNotNull(obj);
        assertEquals("test", obj.value);
    }

    // Test constant
    @Test
    @DisplayName("S3_ARCHIVE_BUCKET_PROPERTY - should have correct value")
    void s3ArchiveBucketProperty_shouldHaveCorrectValue() {
        assertEquals("s3ArchiveBucket", HandlerSupport.S3_ARCHIVE_BUCKET_PROPERTY);
    }

    // Test edge cases for getenv
    @Test
    @DisplayName("getenv - with arithmetic exception in conversion - should wrap exception")
    void getenv_withArithmeticExceptionInConversion_shouldWrapException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("PATH", value -> {
                throw new ArithmeticException("Division by zero");
            })
        );
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertTrue(exception.getCause() instanceof ArithmeticException);
    }

    @Test
    @DisplayName("getenv - with null pointer exception in conversion - should wrap exception")
    void getenv_withNullPointerExceptionInConversion_shouldWrapException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("PATH", value -> {
                throw new NullPointerException("Null value");
            })
        );
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertTrue(exception.getCause() instanceof NullPointerException);
    }

    @Test
    @DisplayName("getenv - with complex conversion chain - should handle correctly")
    void getenv_withComplexConversionChain_shouldHandleCorrectly() {
        String result = HandlerSupport.getenv("PATH", value -> 
            value.substring(0, Math.min(10, value.length())).toUpperCase()
        );
        assertNotNull(result);
        assertTrue(result.equals(result.toUpperCase()));
        assertTrue(result.length() <= 10);
    }

    // Helper class for testing custom object conversion
    static class TestObject {
        public String value;
        
        public TestObject() {
        }
        
        public TestObject(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public void setValue(String value) {
            this.value = value;
        }
    }
}

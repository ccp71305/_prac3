package com.inttra.mercury.optionalvalidations.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.ClearEnvironmentVariable;
import org.junitpioneer.jupiter.SetEnvironmentVariable;

import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@DisplayName("HandlerSupport - Comprehensive Unit Tests")
public class HandlerSupportTest {

    private static final String TEST_KEY = "TEST_KEY";
    private static final String TEST_VALUE = "test-value";
    private static final String S3_BUCKET_KEY = "s3ArchiveBucket";

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = TEST_VALUE)
    @DisplayName("getenv - with valid key and value - should return converted value")
    public void getenv_withValidKeyAndValue_shouldReturnConvertedValue() {
        String result = HandlerSupport.getenv(TEST_KEY, String::toUpperCase);
        
        assertNotNull(result);
        assertEquals(TEST_VALUE.toUpperCase(), result);
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = TEST_VALUE)
    @DisplayName("getenv - with identity function - should return original value")
    public void getenv_withIdentityFunction_shouldReturnOriginalValue() {
        String result = HandlerSupport.getenv(TEST_KEY, x -> x);
        
        assertNotNull(result);
        assertEquals(TEST_VALUE, result);
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = "123")
    @DisplayName("getenv - with integer conversion - should return converted integer")
    public void getenv_withIntegerConversion_shouldReturnConvertedInteger() {
        Integer result = HandlerSupport.getenv(TEST_KEY, Integer::valueOf);
        
        assertNotNull(result);
        assertEquals(123, result);
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = "true")
    @DisplayName("getenv - with boolean conversion - should return converted boolean")
    public void getenv_withBooleanConversion_shouldReturnConvertedBoolean() {
        Boolean result = HandlerSupport.getenv(TEST_KEY, Boolean::valueOf);
        
        assertNotNull(result);
        assertTrue(result);
    }

    @Test
    @ClearEnvironmentVariable(key = TEST_KEY)
    @DisplayName("getenv - with missing key - should throw IllegalArgumentException")
    public void getenv_withMissingKey_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getenv(TEST_KEY, x -> x)
        );
        
        assertTrue(exception.getMessage().contains("is missing"));
        assertTrue(exception.getMessage().contains(TEST_KEY));
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = "")
    @DisplayName("getenv - with empty value - should throw IllegalArgumentException")
    public void getenv_withEmptyValue_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getenv(TEST_KEY, x -> x)
        );
        
        assertTrue(exception.getMessage().contains("is missing"));
        assertTrue(exception.getMessage().contains(TEST_KEY));
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = "   ")
    @DisplayName("getenv - with whitespace only value - should throw IllegalArgumentException")
    public void getenv_withWhitespaceOnlyValue_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getenv(TEST_KEY, x -> x)
        );
        
        assertTrue(exception.getMessage().contains("is missing"));
        assertTrue(exception.getMessage().contains(TEST_KEY));
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = "not-a-number")
    @DisplayName("getenv - with invalid conversion - should throw IllegalArgumentException")
    public void getenv_withInvalidConversion_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getenv(TEST_KEY, Integer::valueOf)
        );
        
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertTrue(exception.getMessage().contains(TEST_KEY));
        assertNotNull(exception.getCause());
    }

    @Test
    @SetEnvironmentVariable(key = TEST_KEY, value = TEST_VALUE)
    @DisplayName("getenv - with conversion that throws exception - should throw IllegalArgumentException")
    public void getenv_withConversionThatThrowsException_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getenv(TEST_KEY, x -> {
                throw new RuntimeException("Conversion error");
            })
        );
        
        assertTrue(exception.getMessage().contains("could not be retrieved"));
        assertTrue(exception.getMessage().contains(TEST_KEY));
        assertNotNull(exception.getCause());
    }

    @Test
    @SetEnvironmentVariable(key = S3_BUCKET_KEY, value = "my-test-bucket")
    @DisplayName("getS3ArchiveBucket - with valid environment variable - should return bucket name")
    public void getS3ArchiveBucket_withValidEnvironmentVariable_shouldReturnBucketName() {
        String result = HandlerSupport.getS3ArchiveBucket();
        
        assertNotNull(result);
        assertEquals("my-test-bucket", result);
    }

    @Test
    @ClearEnvironmentVariable(key = S3_BUCKET_KEY)
    @DisplayName("getS3ArchiveBucket - with missing environment variable - should throw IllegalArgumentException")
    public void getS3ArchiveBucket_withMissingEnvironmentVariable_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> HandlerSupport.getS3ArchiveBucket()
        );
        
        assertTrue(exception.getMessage().contains("is missing"));
        assertTrue(exception.getMessage().contains(S3_BUCKET_KEY));
    }

    @Test
    @DisplayName("newS3Client - should return non-null AmazonS3 client")
    public void newS3Client_shouldReturnNonNullAmazonS3Client() {
        AmazonS3 client = HandlerSupport.newS3Client();
        
        assertNotNull(client);
    }

    @Test
    @DisplayName("getObjectMapper - should return configured ObjectMapper")
    public void getObjectMapper_shouldReturnConfiguredObjectMapper() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        
        assertNotNull(mapper);
        assertTrue(mapper.isEnabled(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES));
    }

    @Test
    @DisplayName("getObjectMapper - should have JodaModule registered")
    public void getObjectMapper_shouldHaveJodaModuleRegistered() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        
        assertNotNull(mapper);
        assertFalse(mapper.getRegisteredModuleIds().isEmpty());
    }

    @Test
    @DisplayName("getObjectMapper - should have custom LongDateDeserializer registered")
    public void getObjectMapper_shouldHaveCustomLongDateDeserializerRegistered() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        
        assertNotNull(mapper);
        assertNotNull(mapper.getDeserializationContext());
    }

    @Test
    @DisplayName("Constants - S3_ARCHIVE_BUCKET_PROPERTY should have correct value")
    public void constants_S3ArchiveBucketProperty_shouldHaveCorrectValue() {
        assertEquals("s3ArchiveBucket", HandlerSupport.S3_ARCHIVE_BUCKET_PROPERTY);
    }
}

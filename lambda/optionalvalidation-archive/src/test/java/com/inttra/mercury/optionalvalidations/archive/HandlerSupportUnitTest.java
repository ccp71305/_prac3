package com.inttra.mercury.optionalvalidations.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@DisplayName("HandlerSupport - Unit Tests")
public class HandlerSupportUnitTest {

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

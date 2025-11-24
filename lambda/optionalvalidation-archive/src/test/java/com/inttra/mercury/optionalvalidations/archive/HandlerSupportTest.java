package com.inttra.mercury.optionalvalidations.archive;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.ObjectMapper;

public class HandlerSupportTest {

    private static final String ENV_KEY = "s3ArchiveBucket";
    private static final String ENV_VALUE = "test-bucket";

    @BeforeEach
    public void setUp() {
        System.setProperty(ENV_KEY, ENV_VALUE); // simulate env var
    }

    @AfterEach
    public void cleanUp() {
        System.clearProperty(ENV_KEY);
    }

    @Test
    public void testGetEnv() {
        String actualEnvValue = System.getenv(ENV_KEY);
        if (actualEnvValue != null && !actualEnvValue.isEmpty()) {
            String result = HandlerSupport.getenv(ENV_KEY, val -> val.toUpperCase());
            assertEquals(actualEnvValue.toUpperCase(), result);
        } else {
            Exception exception = assertThrows(IllegalArgumentException.class, () ->
                    HandlerSupport.getenv(ENV_KEY, val -> val.toUpperCase())
            );
            assertTrue(exception.getMessage().contains("is missing"));
        }
    }

    @Test
    public void testGetEnvThrowsIfMissing() {
        System.clearProperty(ENV_KEY);
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                HandlerSupport.getenv(ENV_KEY, val -> val)
        );
        assertTrue(exception.getMessage().contains("is missing"));
    }

    @Test
    public void testNewS3ClientReturnsClient() {
        AmazonS3 client = HandlerSupport.newS3Client();
        assertNotNull(client);
    }

    @Test
    public void testGetObjectMapperConfiguration() {
        ObjectMapper mapper = HandlerSupport.getObjectMapper();
        assertNotNull(mapper);
        assertTrue(mapper.isEnabled(com.fasterxml.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES));
        assertNotNull(mapper.findModules());
    }

}

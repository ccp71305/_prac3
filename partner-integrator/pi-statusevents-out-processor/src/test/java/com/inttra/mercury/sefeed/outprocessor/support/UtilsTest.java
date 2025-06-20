package com.inttra.mercury.sefeed.outprocessor.support;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UtilsTest {

    @Test
    void testSsmParameterlookup() {

        try (MockedStatic<AWSSimpleSystemsManagementClientBuilder> builderMock = Mockito.mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            // Mock the AWSSimpleSystemsManagementClientBuilder to return a mock client
            AWSSimpleSystemsManagement mockClient = mock(AWSSimpleSystemsManagement.class);
            builderMock.when(AWSSimpleSystemsManagementClientBuilder::defaultClient).thenReturn(mockClient);

            // Mock AWS SSM client
            GetParametersResult mockResult = new GetParametersResult();
            Parameter mockParameter = new Parameter().withValue("mockValue");
            mockResult.setParameters(Collections.singletonList(mockParameter));

            // Mock behavior for the client
            when(mockClient.getParameters(any(GetParametersRequest.class))).thenReturn(mockResult);

            // Test valid parameter
            String result = Utils.ssmParameterlookup("validParameter");
            assertEquals("mockValue", result);

            // Test invalid parameter
            when(mockClient.getParameters(any(GetParametersRequest.class))).thenReturn(new GetParametersResult().withInvalidParameters(Collections.singletonList("invalidParameter")));
            assertThrows(IllegalArgumentException.class, () -> Utils.ssmParameterlookup("invalidParameter"));

            // Test null or empty parameter
            assertThrows(IllegalArgumentException.class, () -> Utils.ssmParameterlookup(null));
            assertThrows(IllegalArgumentException.class, () -> Utils.ssmParameterlookup(""));
        }
    }

    @Test
    void testNewObjectMapper() {
        // Call the method to get the ObjectMapper instance
        ObjectMapper objectMapper = Utils.newObjectMapper();

        // Assert that the ObjectMapper is not null
        assertNotNull(objectMapper, "ObjectMapper should not be null");

        // Assert that the ObjectMapper has the expected configuration
        assertTrue(objectMapper.isEnabled(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES),
                "ObjectMapper should have case-insensitive properties enabled");
    }

    @Test
    void testFromJson() {
        ObjectMapper objectMapper = new ObjectMapper();

        // Test valid JSON
        String validJson = "{\"name\":\"John\",\"age\":30}";
        TestClass result = Utils.fromJson(objectMapper, validJson, TestClass.class);
        assertNotNull(result);
        assertEquals("John", result.getName());
        assertEquals(30, result.getAge());

        // Test invalid JSON
        String invalidJson = "{\"name\":\"John\",\"age\":}";
        assertThrows(RuntimeException.class, () -> Utils.fromJson(objectMapper, invalidJson, TestClass.class));

        // Test null JSON string
        assertThrows(RuntimeException.class, () -> Utils.fromJson(objectMapper, null, TestClass.class));
    }

    @Test
    void testToJson() {
        ObjectMapper objectMapper = Utils.newObjectMapper();

        // Test valid object serialization
        TestClass testObject = new TestClass();
        testObject.setName("John");
        testObject.setAge(30);
        String jsonResult = Utils.toJson(objectMapper, testObject);
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"name\":\"John\""));
        assertTrue(jsonResult.contains("\"age\":30"));
    }

    // Helper class for testing
    static class TestClass {
        private String name;
        private int age;

        // Getters and setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}
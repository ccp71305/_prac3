package com.inttra.mercury.cargo.visibility.grpc;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageUtilsTest {

    @Mock
    private MessageKeys messageKeys;

    @Test
    void shouldReturnMapWithProtobufTokenWhenKeysProvided() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        String expectedProtoName = "INTTRACWSubscriptionRequestChangeEvent";
        when(messageKeys.getProtoName()).thenReturn(expectedProtoName);

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).containsEntry("protobuf", expectedProtoName);
        assertThat(result).hasSize(1);
        verify(messageKeys).getProtoName();
    }

    @Test
    void shouldReturnMapWithSingleProtobufEntry() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("TestProtoName");

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).containsOnlyKeys("protobuf");
        assertThat(result.get("protobuf")).isEqualTo("TestProtoName");
    }

    @Test
    void shouldReturnMapWithNullValueWhenProtoNameIsNull() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn(null);

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).containsKey("protobuf");
        assertThat(result.get("protobuf")).isNull();
        assertThat(result).hasSize(1);
    }

    @Test
    void shouldReturnMapWithEmptyStringWhenProtoNameIsEmpty() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("");

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).containsEntry("protobuf", "");
        assertThat(result).hasSize(1);
    }

    @Test
    void shouldReturnNewMapInstanceForEachCall() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("ProtoName1");

        // Act
        Map<String, String> result1 = MessageUtils.getPublisherTokens(messageKeys);
        Map<String, String> result2 = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result1).isNotSameAs(result2);
        assertThat(result1).isEqualTo(result2);
    }

    @Test
    void shouldReturnModifiableMap() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("TestProto");

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);
        result.put("additional", "value");

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsEntry("protobuf", "TestProto");
        assertThat(result).containsEntry("additional", "value");
    }

    @Test
    void shouldHandleSpecialCharactersInProtoName() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        String specialProtoName = "Proto.Name-With_Special@Chars#123";
        when(messageKeys.getProtoName()).thenReturn(specialProtoName);

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).containsEntry("protobuf", specialProtoName);
    }

    @Test
    void shouldHandleLongProtoName() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        String longProtoName = "VeryLongProtobufNameThatExceedsNormalLengthExpectations".repeat(10);
        when(messageKeys.getProtoName()).thenReturn(longProtoName);

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).containsEntry("protobuf", longProtoName);
        assertThat(result.get("protobuf")).hasSize(longProtoName.length());
    }

    @Test
    void shouldVerifyGetProtoNameIsCalledExactlyOnce() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("TestProto");

        // Act
        MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        verify(messageKeys).getProtoName();
    }

    @Test
    void shouldReturnHashMapType() {
        // Arrange
        MockitoAnnotations.openMocks(this);
        when(messageKeys.getProtoName()).thenReturn("TestProto");

        // Act
        Map<String, String> result = MessageUtils.getPublisherTokens(messageKeys);

        // Assert
        assertThat(result).isInstanceOf(java.util.HashMap.class);
    }
}


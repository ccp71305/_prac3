package com.inttra.mercury.visibility.wm.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilitySubscriptionDao Tests")
class CargoVisibilitySubscriptionDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private CargoVisibilitySubscriptionDao dao;

    @BeforeEach
    void setUp() {
        dao = new CargoVisibilitySubscriptionDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    @DisplayName("Should successfully find subscription by id")
    void shouldFindSubscriptionById() {
        // Given
        String subscriptionId = "subscription-123";
        CargoVisibilitySubscription expectedSubscription = CargoVisibilitySubscription.builder()
                .hashKey(subscriptionId)
                .bookingNumber("BOOK123")
                .build();

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenReturn(expectedSubscription);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expectedSubscription);
        assertThat(result.get().getHashKey()).isEqualTo(subscriptionId);
        assertThat(result.get().getBookingNumber()).isEqualTo("BOOK123");

        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should return empty Optional when subscription not found")
    void shouldReturnEmptyWhenSubscriptionNotFound() {
        // Given
        String subscriptionId = "non-existent-id";

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenReturn(null);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should return empty Optional when id is null")
    void shouldReturnEmptyWhenIdIsNull() {
        // Given
        String subscriptionId = null;

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        verify(dynamoDBMapper, never()).load(eq(CargoVisibilitySubscription.class), anyString());
    }

    @Test
    @DisplayName("Should return empty Optional when id is empty string")
    void shouldReturnEmptyWhenIdIsEmptyString() {
        // Given
        String subscriptionId = "";

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        verify(dynamoDBMapper, never()).load(eq(CargoVisibilitySubscription.class), anyString());
    }

    @Test
    @DisplayName("Should call DynamoDB with blank id and return empty when not found")
    void shouldCallDynamoDBWithBlankId() {
        // Given
        String subscriptionId = "   "; // Guava's Strings.isNullOrEmpty() does NOT treat whitespace as empty

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenReturn(null);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        // Note: Blank strings (whitespace only) are NOT filtered out by Strings.isNullOrEmpty()
        // So DynamoDB IS called with the blank string
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should return empty Optional when DynamoDB throws exception")
    void shouldReturnEmptyWhenDynamoDBThrowsException() {
        // Given
        String subscriptionId = "subscription-456";
        RuntimeException dynamoException = new RuntimeException("DynamoDB connection error");

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenThrow(dynamoException);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should handle various exception types gracefully")
    void shouldHandleVariousExceptionTypesGracefully() {
        // Given
        String subscriptionId = "subscription-789";
        IllegalArgumentException illegalArgException = new IllegalArgumentException("Invalid argument");

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenThrow(illegalArgException);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isEmpty();
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should successfully find subscription with all fields populated")
    void shouldFindSubscriptionWithAllFieldsPopulated() {
        // Given
        String subscriptionId = "full-subscription-id";
        CargoVisibilitySubscription fullSubscription = CargoVisibilitySubscription.builder()
                .hashKey(subscriptionId)
                .bookingNumber("FULL-BOOKING-123")
                .subscriptionReference("SUB-REF-456")
                .carrierScac("MAEU")
                .carrierName("Maersk Line")
                .originUNLOC("USNYC")
                .destinationUNLOC("CNSHA")
                .enableLocationTracking(true)
                .build();

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenReturn(fullSubscription);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getHashKey()).isEqualTo(subscriptionId);
        assertThat(result.get().getBookingNumber()).isEqualTo("FULL-BOOKING-123");
        assertThat(result.get().getSubscriptionReference()).isEqualTo("SUB-REF-456");
        assertThat(result.get().getCarrierScac()).isEqualTo("MAEU");
        assertThat(result.get().getCarrierName()).isEqualTo("Maersk Line");
        assertThat(result.get().getOriginUNLOC()).isEqualTo("USNYC");
        assertThat(result.get().getDestinationUNLOC()).isEqualTo("CNSHA");
        assertThat(result.get().isEnableLocationTracking()).isTrue();

        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should handle special characters in id")
    void shouldHandleSpecialCharactersInId() {
        // Given
        String subscriptionId = "subscription-with-special-chars-!@#$%";
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(subscriptionId)
                .bookingNumber("SPECIAL-BOOK")
                .build();

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, subscriptionId))
                .thenReturn(subscription);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getHashKey()).isEqualTo(subscriptionId);
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, subscriptionId);
    }

    @Test
    @DisplayName("Should handle very long id strings")
    void shouldHandleVeryLongIdStrings() {
        // Given
        String longId = "a".repeat(255); // Very long ID
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(longId)
                .bookingNumber("LONG-ID-BOOK")
                .build();

        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, longId))
                .thenReturn(subscription);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(longId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getHashKey()).isEqualTo(longId);
        verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, longId);
    }

    @Test
    @DisplayName("Should verify correct DynamoDB class parameter is used")
    void shouldVerifyCorrectDynamoDBClassParameter() {
        // Given
        String subscriptionId = "class-verification-id";
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(subscriptionId)
                .build();

        when(dynamoDBMapper.load(eq(CargoVisibilitySubscription.class), eq(subscriptionId)))
                .thenReturn(subscription);

        // When
        Optional<CargoVisibilitySubscription> result = dao.findById(subscriptionId);

        // Then
        assertThat(result).isPresent();
        verify(dynamoDBMapper).load(eq(CargoVisibilitySubscription.class), eq(subscriptionId));
    }
}


package com.inttra.mercury.visibility.wm.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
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
        dao = Mockito.spy(new CargoVisibilitySubscriptionDao(dynamoDBMapper, dynamoDBMapperConfig));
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

    // ========================================================================
    // Tests for findBySubscriptionReference
    // ========================================================================

    @Nested
    @DisplayName("findBySubscriptionReference Tests")
    class FindBySubscriptionReferenceTests {

        @Test
        @DisplayName("Should return empty when subscriptionReference is null")
        void shouldReturnEmptyWhenSubscriptionReferenceIsNull() {
            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference(null);

            // Then
            assertThat(result).isEmpty();
            verify(dynamoDBMapper, never()).load(eq(CargoVisibilitySubscription.class), anyString());
        }

        @Test
        @DisplayName("Should return empty when subscriptionReference is empty")
        void shouldReturnEmptyWhenSubscriptionReferenceIsEmpty() {
            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("");

            // Then
            assertThat(result).isEmpty();
            verify(dynamoDBMapper, never()).load(eq(CargoVisibilitySubscription.class), anyString());
        }

        @Test
        @DisplayName("Should return empty when index query returns null")
        void shouldReturnEmptyWhenIndexReturnsNull() {
            // Given
            doReturn(null).when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty when index query returns empty list")
        void shouldReturnEmptyWhenIndexReturnsEmptyList() {
            // Given
            doReturn(Collections.emptyList()).when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty when index returns keys but load returns null for all")
        void shouldReturnEmptyWhenLoadReturnsNullForAllIndexResults() {
            // Given
            CargoVisibilitySubscription keyObj = new CargoVisibilitySubscription();
            keyObj.setHashKey("hash1");
            doReturn(new java.util.ArrayList<>(List.of(keyObj)))
                    .when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(null);

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isEmpty();
            verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, "hash1");
        }

        @Test
        @DisplayName("Should return subscription when single index result loads successfully")
        void shouldReturnSubscriptionWhenSingleIndexResultLoads() {
            // Given
            CargoVisibilitySubscription keyObj = new CargoVisibilitySubscription();
            keyObj.setHashKey("hash1");
            doReturn(new java.util.ArrayList<>(List.of(keyObj)))
                    .when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            CargoVisibilitySubscription fullObj = CargoVisibilitySubscription.builder()
                    .hashKey("hash1")
                    .subscriptionReference("SUB-REF-123")
                    .bookingNumber("BOOK-456")
                    .modifiedOn(new Date())
                    .build();
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj);

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getHashKey()).isEqualTo("hash1");
            assertThat(result.get().getSubscriptionReference()).isEqualTo("SUB-REF-123");
            assertThat(result.get().getBookingNumber()).isEqualTo("BOOK-456");
            verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, "hash1");
        }

        @Test
        @DisplayName("Should return latest subscription when multiple index results load successfully")
        void shouldReturnLatestWhenMultipleIndexResultsLoad() {
            // Given
            Date now = new Date();
            Date later = new Date(now.getTime() + 10000);

            CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
            keyObj1.setHashKey("hash1");
            CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
            keyObj2.setHashKey("hash2");
            doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2)))
                    .when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            CargoVisibilitySubscription fullObj1 = new CargoVisibilitySubscription();
            fullObj1.setHashKey("hash1");
            fullObj1.setModifiedOn(now);

            CargoVisibilitySubscription fullObj2 = new CargoVisibilitySubscription();
            fullObj2.setHashKey("hash2");
            fullObj2.setModifiedOn(later);

            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj1);
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(fullObj2);
            verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, "hash1");
            verify(dynamoDBMapper).load(CargoVisibilitySubscription.class, "hash2");
        }

        @Test
        @DisplayName("Should handle null modifiedOn when sorting multiple results")
        void shouldHandleNullModifiedOnWhenSorting() {
            // Given
            CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
            keyObj1.setHashKey("hash1");
            CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
            keyObj2.setHashKey("hash2");
            doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2)))
                    .when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            CargoVisibilitySubscription fullObj1 = new CargoVisibilitySubscription();
            fullObj1.setHashKey("hash1");
            fullObj1.setModifiedOn(null);

            CargoVisibilitySubscription fullObj2 = new CargoVisibilitySubscription();
            fullObj2.setHashKey("hash2");
            fullObj2.setModifiedOn(new Date());

            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj1);
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(fullObj2);
        }

        @Test
        @DisplayName("Should return partial results when some loads return null")
        void shouldReturnPartialResultsWhenSomeLoadsReturnNull() {
            // Given
            CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
            keyObj1.setHashKey("hash1");
            CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
            keyObj2.setHashKey("hash2");
            doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2)))
                    .when(dao).findBySubscriptionReferenceFromIndex("SUB-REF-123");

            CargoVisibilitySubscription fullObj2 = CargoVisibilitySubscription.builder()
                    .hashKey("hash2")
                    .subscriptionReference("SUB-REF-123")
                    .modifiedOn(new Date())
                    .build();
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(null);
            when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);

            // When
            Optional<CargoVisibilitySubscription> result = dao.findBySubscriptionReference("SUB-REF-123");

            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(fullObj2);
        }
    }

    // ========================================================================
    // Tests for findBySubscriptionReferenceFromIndex
    // ========================================================================

    @Nested
    @DisplayName("findBySubscriptionReferenceFromIndex Tests")
    class FindBySubscriptionReferenceFromIndexTests {

        @Test
        @DisplayName("Should return empty list when subscriptionReference is null")
        void shouldReturnEmptyListWhenNull() {
            // When
            List<CargoVisibilitySubscription> result = dao.findBySubscriptionReferenceFromIndex(null);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when subscriptionReference is empty")
        void shouldReturnEmptyListWhenEmpty() {
            // When
            List<CargoVisibilitySubscription> result = dao.findBySubscriptionReferenceFromIndex("");

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when subscriptionReference is whitespace only")
        void shouldReturnEmptyListWhenWhitespaceOnly() {
            // When
            List<CargoVisibilitySubscription> result = dao.findBySubscriptionReferenceFromIndex("   ");

            // Then
            assertThat(result).isEmpty();
        }
    }
}


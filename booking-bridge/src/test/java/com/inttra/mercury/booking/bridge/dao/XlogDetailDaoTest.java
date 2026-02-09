package com.inttra.mercury.booking.bridge.dao;

import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link XlogDetailDao}.
 * <p>
 * Tests the DAO layer by mocking the DatabaseRepository dependency.
 * For integration tests with actual DynamoDB, see {@link XlogDetailDaoIT}.
 * </p>
 * 
 * <p>Test Coverage:</p>
 * <ul>
 *   <li>Constructor validation</li>
 *   <li>Save operations with validation and error handling</li>
 *   <li>FindByXlogId operations including edge cases</li>
 *   <li>Exception handling and error scenarios</li>
 *   <li>Repository interaction verification</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("XlogDetailDao Unit Tests")
class XlogDetailDaoTest {

    @Mock
    private DatabaseRepository<XlogDetail, DefaultPartitionKey<String>> mockRepository;

    private XlogDetailDao dao;

    @BeforeEach
    void setUp() {
        dao = new XlogDetailDao(mockRepository);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("should throw IllegalArgumentException when repository is null")
        void shouldThrowExceptionWhenRepositoryIsNull() {
            // When/Then
            assertThatThrownBy(() -> new XlogDetailDao(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("repository must not be null");
        }

        @Test
        @DisplayName("should create DAO successfully with valid repository")
        void shouldCreateDaoSuccessfully() {
            // When
            XlogDetailDao dao = new XlogDetailDao(mockRepository);

            // Then
            assertThat(dao).isNotNull();
        }
    }

    @Nested
    @DisplayName("Save Operation Tests")
    class SaveOperationTests {

        @Test
        @DisplayName("should save xlogDetail successfully")
        void shouldSaveXlogDetailSuccessfully() {
            // Given
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final XlogDetail xlogDetail = new XlogDetail("XLOG-001", now, expires);
            
            when(mockRepository.save(xlogDetail)).thenReturn(xlogDetail);

            // When
            final XlogDetail result = dao.save(xlogDetail);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getXlogId()).isEqualTo("XLOG-001");
            verify(mockRepository).save(xlogDetail);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when saving null xlogDetail")
        void shouldThrowExceptionWhenSavingNull() {
            // When/Then
            assertThatThrownBy(() -> dao.save(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("xlogDetail must not be null");

            // Verify repository was never called
            verify(mockRepository, never()).save(any(XlogDetail.class));
        }

        @Test
        @DisplayName("should pass through repository save result")
        void shouldPassThroughRepositorySaveResult() {
            // Given
            final Date now = new Date();
            final XlogDetail input = new XlogDetail("XLOG-002", now, null);
            final XlogDetail savedWithVersion = new XlogDetail("XLOG-002", now, null);
            
            when(mockRepository.save(eq(input))).thenReturn(savedWithVersion);

            // When
            final XlogDetail result = dao.save(input);

            // Then
            assertThat(result).isSameAs(savedWithVersion);
        }

        @Test
        @DisplayName("should save xlogDetail with null expiresOn")
        void shouldSaveXlogDetailWithNullExpiry() {
            // Given
            final Date now = new Date();
            final XlogDetail xlogDetail = new XlogDetail("XLOG-NO-TTL", now, null);
            
            when(mockRepository.save(xlogDetail)).thenReturn(xlogDetail);

            // When
            final XlogDetail result = dao.save(xlogDetail);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getExpiresOn()).isNull();
            verify(mockRepository).save(xlogDetail);
        }

        @Test
        @DisplayName("should propagate repository exceptions")
        void shouldPropagateRepositoryExceptions() {
            // Given
            final Date now = new Date();
            final XlogDetail xlogDetail = new XlogDetail("XLOG-ERROR", now, null);
            
            when(mockRepository.save(xlogDetail))
                    .thenThrow(new RuntimeException("Database error"));

            // When/Then
            assertThatThrownBy(() -> dao.save(xlogDetail))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Database error");
        }

        @Test
        @DisplayName("should handle special characters in xlogId")
        void shouldHandleSpecialCharactersInXlogId() {
            // Given
            final Date now = new Date();
            final String specialId = "XLOG-2024-12-26_BOOKING#12345";
            final XlogDetail xlogDetail = new XlogDetail(specialId, now, null);
            
            when(mockRepository.save(xlogDetail)).thenReturn(xlogDetail);

            // When
            final XlogDetail result = dao.save(xlogDetail);

            // Then
            assertThat(result.getXlogId()).isEqualTo(specialId);
            verify(mockRepository).save(xlogDetail);
        }
    }

    @Nested
    @DisplayName("FindByXlogId Operation Tests")
    class FindByXlogIdTests {

        @Test
        @DisplayName("should find existing xlogDetail and return list with single item")
        void shouldFindExistingXlogDetail() {
            // Given
            final String xlogId = "XLOG-001";
            final Date now = new Date();
            final XlogDetail xlogDetail = new XlogDetail(xlogId, now, null);
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.of(xlogDetail));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(xlogId);
            
            // Verify repository was called with correct key and consistent read
            ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
            verify(mockRepository).findById(keyCaptor.capture(), eq(true));
            assertThat(keyCaptor.getValue().getPartitionKey()).isEqualTo(xlogId);
        }

        @Test
        @DisplayName("should return empty list when xlogDetail not found")
        void shouldReturnEmptyListWhenNotFound() {
            // Given
            final String xlogId = "NON-EXISTENT";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.empty());

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).isEmpty();
            verify(mockRepository).findById(any(DefaultPartitionKey.class), eq(true));
        }

        @Test
        @DisplayName("should return empty list when xlogId is null")
        void shouldReturnEmptyListWhenXlogIdIsNull() {
            // Given/When
            final List<XlogDetail> results = dao.findByXlogId(null);

            // Then
            assertThat(results).isEmpty();
            // Repository should still be called (exception is caught)
        }

        @Test
        @DisplayName("should return empty list when xlogId is empty string")
        void shouldReturnEmptyListWhenXlogIdIsEmpty() {
            // Given
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.empty());

            // When
            final List<XlogDetail> results = dao.findByXlogId("");

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should use consistent read when finding by xlogId")
        void shouldUseConsistentRead() {
            // Given
            final String xlogId = "XLOG-CONSISTENT";
            final Date now = new Date();
            final XlogDetail xlogDetail = new XlogDetail(xlogId, now, null);
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.of(xlogDetail));

            // When
            dao.findByXlogId(xlogId);

            // Then
            verify(mockRepository).findById(any(DefaultPartitionKey.class), eq(true));
        }

        @Test
        @DisplayName("should construct DefaultPartitionKey with correct xlogId")
        void shouldConstructCorrectPartitionKey() {
            // Given
            final String xlogId = "XLOG-KEY-TEST";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), anyBoolean()))
                    .thenReturn(Optional.empty());

            // When
            dao.findByXlogId(xlogId);

            // Then
            ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
            verify(mockRepository).findById(keyCaptor.capture(), eq(true));
            
            DefaultPartitionKey<String> capturedKey = keyCaptor.getValue();
            assertThat(capturedKey.getPartitionKey()).isEqualTo(xlogId);
        }

        @Test
        @DisplayName("should handle xlogId with special characters")
        void shouldHandleSpecialCharactersInXlogId() {
            // Given
            final String specialId = "XLOG-2024-12-26_BOOKING#12345";
            final XlogDetail xlogDetail = new XlogDetail(specialId, new Date(), null);
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.of(xlogDetail));

            // When
            final List<XlogDetail> results = dao.findByXlogId(specialId);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(specialId);
        }
    }

    @Nested
    @DisplayName("Exception Handling Tests")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("should catch and handle repository exceptions gracefully")
        void shouldHandleRepositoryExceptionsGracefully() {
            // Given
            final String xlogId = "XLOG-ERROR";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenThrow(new RuntimeException("Database connection error"));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).isEmpty();
            verify(mockRepository).findById(any(DefaultPartitionKey.class), eq(true));
        }

        @Test
        @DisplayName("should handle NullPointerException from repository")
        void shouldHandleNullPointerException() {
            // Given
            final String xlogId = "XLOG-NPE";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenThrow(new NullPointerException("Unexpected null value"));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should handle IllegalArgumentException from repository")
        void shouldHandleIllegalArgumentException() {
            // Given
            final String xlogId = "XLOG-IAE";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenThrow(new IllegalArgumentException("Invalid key format"));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should handle generic Exception from repository")
        void shouldHandleGenericException() {
            // Given
            final String xlogId = "XLOG-GENERIC";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenThrow(new RuntimeException("Generic error"));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Repository Interaction Tests")
    class RepositoryInteractionTests {

        @Test
        @DisplayName("should call repository save exactly once")
        void shouldCallRepositorySaveOnce() {
            // Given
            final Date now = new Date();
            final XlogDetail xlogDetail = new XlogDetail("XLOG-001", now, null);
            
            when(mockRepository.save(xlogDetail)).thenReturn(xlogDetail);

            // When
            dao.save(xlogDetail);

            // Then
            verify(mockRepository).save(xlogDetail);
        }

        @Test
        @DisplayName("should call repository findById exactly once")
        void shouldCallRepositoryFindByIdOnce() {
            // Given
            final String xlogId = "XLOG-001";
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.empty());

            // When
            dao.findByXlogId(xlogId);

            // Then
            verify(mockRepository).findById(any(DefaultPartitionKey.class), eq(true));
        }

        @Test
        @DisplayName("should not call repository when save argument is null")
        void shouldNotCallRepositoryWhenSaveArgumentIsNull() {
            // When/Then
            assertThatThrownBy(() -> dao.save(null))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(mockRepository, never()).save(any(XlogDetail.class));
        }

        @Test
        @DisplayName("should pass exact XlogDetail object to repository save")
        void shouldPassExactObjectToRepositorySave() {
            // Given
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final XlogDetail xlogDetail = new XlogDetail("XLOG-001", now, expires);
            
            when(mockRepository.save(eq(xlogDetail))).thenReturn(xlogDetail);

            // When
            dao.save(xlogDetail);

            // Then
            ArgumentCaptor<XlogDetail> captor = ArgumentCaptor.forClass(XlogDetail.class);
            verify(mockRepository).save(captor.capture());
            assertThat(captor.getValue()).isSameAs(xlogDetail);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("should handle xlogId with whitespace")
        void shouldHandleXlogIdWithWhitespace() {
            // Given
            final String xlogIdWithSpaces = "  XLOG-001  ";
            final XlogDetail xlogDetail = new XlogDetail(xlogIdWithSpaces.trim(), new Date(), null);
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.of(xlogDetail));

            // When
            final List<XlogDetail> results = dao.findByXlogId(xlogIdWithSpaces);

            // Then
            assertThat(results).hasSize(1);
            verify(mockRepository).findById(any(DefaultPartitionKey.class), eq(true));
        }

        @Test
        @DisplayName("should handle very long xlogId")
        void shouldHandleVeryLongXlogId() {
            // Given
            final String longXlogId = "XLOG-" + "A".repeat(1000);
            final XlogDetail xlogDetail = new XlogDetail(longXlogId, new Date(), null);
            
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.of(xlogDetail));

            // When
            final List<XlogDetail> results = dao.findByXlogId(longXlogId);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(longXlogId);
        }

        @Test
        @DisplayName("should handle xlogDetail with all fields populated")
        void shouldHandleXlogDetailWithAllFields() {
            // Given
            final Date created = new Date(1704067200000L);
            final Date expires = new Date(1735689600000L);
            final XlogDetail xlogDetail = new XlogDetail("XLOG-FULL", created, expires);
            
            when(mockRepository.save(xlogDetail)).thenReturn(xlogDetail);

            // When
            final XlogDetail result = dao.save(xlogDetail);

            // Then
            assertThat(result.getXlogId()).isEqualTo("XLOG-FULL");
            assertThat(result.getCreatedDate()).isEqualTo(created);
            assertThat(result.getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should handle consecutive save calls")
        void shouldHandleConsecutiveSaveCalls() {
            // Given
            final Date now = new Date();
            final XlogDetail xlog1 = new XlogDetail("XLOG-001", now, null);
            final XlogDetail xlog2 = new XlogDetail("XLOG-002", now, null);
            
            when(mockRepository.save(any(XlogDetail.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            dao.save(xlog1);
            dao.save(xlog2);

            // Then
            verify(mockRepository).save(xlog1);
            verify(mockRepository).save(xlog2);
        }

        @Test
        @DisplayName("should handle consecutive findByXlogId calls")
        void shouldHandleConsecutiveFindCalls() {
            // Given
            when(mockRepository.findById(any(DefaultPartitionKey.class), eq(true)))
                    .thenReturn(Optional.empty());

            // When
            dao.findByXlogId("XLOG-001");
            dao.findByXlogId("XLOG-002");

            // Then
            @SuppressWarnings("unchecked")
            ArgumentCaptor<DefaultPartitionKey<String>> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
            verify(mockRepository, times(2)).findById(keyCaptor.capture(), eq(true));
            
            List<DefaultPartitionKey<String>> capturedKeys = keyCaptor.getAllValues();
            assertThat(capturedKeys.get(0).getPartitionKey()).isEqualTo("XLOG-001");
            assertThat(capturedKeys.get(1).getPartitionKey()).isEqualTo("XLOG-002");
        }
    }
}

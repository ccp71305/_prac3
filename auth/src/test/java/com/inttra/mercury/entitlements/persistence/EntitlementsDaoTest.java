package com.inttra.mercury.entitlements.persistence;

import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("EntitlementsDao Tests")
class EntitlementsDaoTest {

    @Mock
    private EntitlementsMapper mapper;

    @InjectMocks
    private EntitlementsDao entitlementsDao;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Nested
    @DisplayName("getEntitlements(int networkParticipantId) Tests")
    class GetEntitlementsByNetworkParticipantIdTests {

        @Test
        @DisplayName("should return entitlements for valid networkParticipantId")
        void shouldReturnEntitlementsForValidNetworkParticipantId() {
            // Given
            int networkParticipantId = 12345;
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(networkParticipantId, "BOOKING"),
                    createEntitlement(networkParticipantId, "SHIPMENT")
            );
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).containsExactlyElementsOf(expectedEntitlements);
            verify(mapper).getEntitlements(networkParticipantId);
        }

        @Test
        @DisplayName("should return empty list when no entitlements found for networkParticipantId")
        void shouldReturnEmptyListWhenNoEntitlementsFound() {
            // Given
            int networkParticipantId = 99999;
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlements(networkParticipantId);
        }

        @Test
        @DisplayName("should handle zero networkParticipantId")
        void shouldHandleZeroNetworkParticipantId() {
            // Given
            int networkParticipantId = 0;
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlements(networkParticipantId);
        }

        @Test
        @DisplayName("should handle negative networkParticipantId")
        void shouldHandleNegativeNetworkParticipantId() {
            // Given
            int networkParticipantId = -1;
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlements(networkParticipantId);
        }

        @Test
        @DisplayName("should return single entitlement when only one exists")
        void shouldReturnSingleEntitlement() {
            // Given
            int networkParticipantId = 54321;
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(networkParticipantId, "BOOKING")
            );
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getModule()).isEqualTo("BOOKING");
            verify(mapper).getEntitlements(networkParticipantId);
        }

        @Test
        @DisplayName("should return multiple entitlements when many exist")
        void shouldReturnMultipleEntitlements() {
            // Given
            int networkParticipantId = 11111;
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(networkParticipantId, "BOOKING"),
                    createEntitlement(networkParticipantId, "SHIPMENT"),
                    createEntitlement(networkParticipantId, "NETWORK"),
                    createEntitlement(networkParticipantId, "REGISTRATION")
            );
            when(mapper.getEntitlements(networkParticipantId)).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(networkParticipantId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(4);
            verify(mapper).getEntitlements(networkParticipantId);
        }
    }

    @Nested
    @DisplayName("getEntitlements(String inttraCompanyId) Tests")
    class GetEntitlementsByCompanyIdTests {

        @Test
        @DisplayName("should return entitlements for valid inttraCompanyId")
        void shouldReturnEntitlementsForValidCompanyId() {
            // Given
            String inttraCompanyId = "1000";
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(789, "BOOKING"),
                    createEntitlement(789, "SHIPMENT")
            );
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).containsExactlyElementsOf(expectedEntitlements);
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }

        @Test
        @DisplayName("should return empty list when no entitlements found for companyId")
        void shouldReturnEmptyListWhenNoEntitlementsFoundForCompany() {
            // Given
            String inttraCompanyId = "9999";
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle null inttraCompanyId")
        void shouldHandleNullCompanyId() {
            // Given
            String inttraCompanyId = null;
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle empty string inttraCompanyId")
        void shouldHandleEmptyStringCompanyId() {
            // Given
            String inttraCompanyId = "";
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle numeric string inttraCompanyId")
        void shouldHandleNumericStringCompanyId() {
            // Given
            String inttraCompanyId = "12345";
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(100, "NETWORK")
            );
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle non-numeric string inttraCompanyId")
        void shouldHandleNonNumericStringCompanyId() {
            // Given
            String inttraCompanyId = "ABC123";
            when(mapper.getEntitlementsForCompany(inttraCompanyId)).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getEntitlements(inttraCompanyId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getEntitlementsForCompany(inttraCompanyId);
        }
    }

    @Nested
    @DisplayName("getAllEntitlements() Tests")
    class GetAllEntitlementsTests {

        @Test
        @DisplayName("should return all entitlements")
        void shouldReturnAllEntitlements() {
            // Given
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(100, "BOOKING"),
                    createEntitlement(200, "SHIPMENT"),
                    createEntitlement(300, "NETWORK")
            );
            when(mapper.getAllEntitlements()).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getAllEntitlements();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(3);
            assertThat(result).containsExactlyElementsOf(expectedEntitlements);
            verify(mapper).getAllEntitlements();
        }

        @Test
        @DisplayName("should return empty list when no entitlements exist")
        void shouldReturnEmptyListWhenNoEntitlementsExist() {
            // Given
            when(mapper.getAllEntitlements()).thenReturn(Collections.emptyList());

            // When
            List<Entitlement> result = entitlementsDao.getAllEntitlements();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            verify(mapper).getAllEntitlements();
        }

        @Test
        @DisplayName("should return large list of entitlements")
        void shouldReturnLargeListOfEntitlements() {
            // Given
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(100, "BOOKING"),
                    createEntitlement(200, "SHIPMENT"),
                    createEntitlement(300, "NETWORK"),
                    createEntitlement(400, "REGISTRATION"),
                    createEntitlement(500, "VISIBILITY"),
                    createEntitlement(600, "RATES")
            );
            when(mapper.getAllEntitlements()).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getAllEntitlements();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(6);
            verify(mapper).getAllEntitlements();
        }

        @Test
        @DisplayName("should return single entitlement when only one exists globally")
        void shouldReturnSingleEntitlementWhenOnlyOneExists() {
            // Given
            List<Entitlement> expectedEntitlements = Arrays.asList(
                    createEntitlement(999, "BOOKING")
            );
            when(mapper.getAllEntitlements()).thenReturn(expectedEntitlements);

            // When
            List<Entitlement> result = entitlementsDao.getAllEntitlements();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getModule()).isEqualTo("BOOKING");
            verify(mapper).getAllEntitlements();
        }
    }

    @Nested
    @DisplayName("isCompanyEBillOfLadingProvider(Integer inttraCompanyId) Tests")
    class IsCompanyEBillOfLadingProviderTests {

        @Test
        @DisplayName("should return true when mapper returns 1")
        void shouldReturnTrueWhenMapperReturnsOne() {
            // Given
            Integer inttraCompanyId = 1000;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(1);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isTrue();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should return false when mapper returns 0")
        void shouldReturnFalseWhenMapperReturnsZero() {
            // Given
            Integer inttraCompanyId = 2000;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(0);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isFalse();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should return false when mapper returns negative value")
        void shouldReturnFalseWhenMapperReturnsNegative() {
            // Given
            Integer inttraCompanyId = 3000;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(-1);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isFalse();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should return false when mapper returns value greater than 1")
        void shouldReturnFalseWhenMapperReturnsGreaterThanOne() {
            // Given
            Integer inttraCompanyId = 4000;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(5);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isFalse();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle null inttraCompanyId")
        void shouldHandleNullCompanyId() {
            // Given
            Integer inttraCompanyId = null;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(0);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isFalse();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle zero inttraCompanyId and return false")
        void shouldHandleZeroCompanyIdReturnFalse() {
            // Given
            Integer inttraCompanyId = 0;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(0);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isFalse();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle zero inttraCompanyId and return true when provider")
        void shouldHandleZeroCompanyIdReturnTrue() {
            // Given
            Integer inttraCompanyId = 0;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(1);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isTrue();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }

        @Test
        @DisplayName("should handle large inttraCompanyId value")
        void shouldHandleLargeCompanyId() {
            // Given
            Integer inttraCompanyId = Integer.MAX_VALUE;
            when(mapper.isCompanyEBillOfLadingProvider(inttraCompanyId)).thenReturn(1);

            // When
            boolean result = entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);

            // Then
            assertThat(result).isTrue();
            verify(mapper).isCompanyEBillOfLadingProvider(inttraCompanyId);
        }
    }

    // Helper method
    private Entitlement createEntitlement(int networkParticipantId, String module) {
        Entitlement entitlement = new Entitlement();
        entitlement.setNetworkParticipantId(networkParticipantId);
        entitlement.setModule(module);
        entitlement.setRootPath("/api/" + module.toLowerCase());
        return entitlement;
    }
}

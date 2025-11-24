package com.inttra.mercury.rates.spot.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.canonical.SpotRatesDetail;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SpotRatesDaoTest {

    private DynamoDBMapper dynamoDBMapper;
    private DynamoDBMapperConfig dynamoDBMapperConfig;
    private SpotRatesDao spotRatesDao;
    private ArgumentCaptor<SpotRatesDetail> spotRatesDetailCaptor;

    private List<SpotRatesDetail> mockOfferKeyResults;
    private List<SpotRatesDetail> mockIndexResults;

    @BeforeEach
    void setUp() {
        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);
        spotRatesDetailCaptor = ArgumentCaptor.forClass(SpotRatesDetail.class);

        mockOfferKeyResults = new ArrayList<>();
        mockIndexResults = new ArrayList<>();

        spotRatesDao = new SpotRatesDao(dynamoDBMapper, dynamoDBMapperConfig) {
            @SneakyThrows
            @Override
            protected List<SpotRatesDetail> query(String hashKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return new ArrayList<>(mockOfferKeyResults);
            }

            @SneakyThrows
            @Override
            protected List<SpotRatesDetail> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return new ArrayList<>(mockIndexResults);
            }
        };
    }

    @Test
    void constructor_shouldInitializeSuccessfully() {
        // When
        SpotRatesDao dao = new SpotRatesDao(dynamoDBMapper, dynamoDBMapperConfig);

        // Then
        assertThat(dao).isNotNull();
    }

    @Test
    void findByOfferKey_shouldReturnDetailsForValidOfferKey() {
        // Given
        String offerKey = "offer-123";
        SpotRatesDetail detail1 = createSpotRatesDetail("offer-123", "SPOT-001");
        SpotRatesDetail detail2 = createSpotRatesDetail("offer-123", "SPOT-002");
        mockOfferKeyResults.add(detail1);
        mockOfferKeyResults.add(detail2);

        // When
        List<SpotRatesDetail> result = spotRatesDao.findByOfferKey(offerKey);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSpotRateKey()).isEqualTo("offer-123");
        assertThat(result.get(1).getSpotRateKey()).isEqualTo("offer-123");
    }

    @Test
    void findByOfferKey_shouldReturnEmptyList_whenNoRecordsFound() {
        // Given
        String offerKey = "offer-nonexistent";
        mockOfferKeyResults.clear();

        // When
        List<SpotRatesDetail> result = spotRatesDao.findByOfferKey(offerKey);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void findBySpotRateId_shouldQueryIndexThenOfferKey() {
        // Given
        String spotRateId = "SPOT-123";
        String offerKey = "offer-key-456";

        // Index query returns one detail with the offer key
        SpotRatesDetail indexDetail = createSpotRatesDetail(offerKey, spotRateId);
        mockIndexResults.add(indexDetail);

        // Offer key query returns multiple details
        SpotRatesDetail detail1 = createSpotRatesDetail(offerKey, "SPOT-123");
        SpotRatesDetail detail2 = createSpotRatesDetail(offerKey, "SPOT-124");
        mockOfferKeyResults.add(detail1);
        mockOfferKeyResults.add(detail2);

        // When
        List<SpotRatesDetail> result = spotRatesDao.findBySpotRateId(spotRateId);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSpotRateKey()).isEqualTo(offerKey);
        assertThat(result.get(1).getSpotRateKey()).isEqualTo(offerKey);
    }

    @Test
    void findBySpotRateId_shouldReturnEmptyList_whenIndexQueryReturnsNothing() {
        // Given
        String spotRateId = "SPOT-NONEXISTENT";
        mockIndexResults.clear();

        // When
        List<SpotRatesDetail> result = spotRatesDao.findBySpotRateId(spotRateId);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void findBySpotRateId_shouldReturnEmptyList_whenOfferKeyQueryReturnsNothing() {
        // Given
        String spotRateId = "SPOT-123";
        String offerKey = "offer-key-789";

        // Index query returns one detail
        SpotRatesDetail indexDetail = createSpotRatesDetail(offerKey, spotRateId);
        mockIndexResults.add(indexDetail);

        // But offer key query returns nothing
        mockOfferKeyResults.clear();

        // When
        List<SpotRatesDetail> result = spotRatesDao.findBySpotRateId(spotRateId);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void saveSpotRates_shouldSaveSpotRatesDetailWithCorrectData() {
        // Given
        String inttraCompanyId = "company-123";
        String carrierResponse = "{\"response\": \"data\"}";

        OffsetDateTime createdDate = OffsetDateTime.of(2024, 1, 15, 10, 30, 0, 0, ZoneOffset.UTC);
        Audit audit = createAudit(createdDate);

        SpotRates spotRates = createSpotRates("SR-001");

        // When
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);

        // Then
        verify(dynamoDBMapper).save(spotRatesDetailCaptor.capture());

        SpotRatesDetail captured = spotRatesDetailCaptor.getValue();
        assertThat(captured).isNotNull();
        assertThat(captured.getSpotRateKey()).isNotNull();
        assertThat(captured.getSpotRateKey()).hasSize(32); // UUID without dashes
        assertThat(captured.getSpotRateId()).isEqualTo("SR-001");
        assertThat(captured.getCarrierId()).isEqualTo(inttraCompanyId);
        assertThat(captured.getAudit()).isEqualTo(audit);
        assertThat(captured.getSpotRates()).isEqualTo(spotRates);
        assertThat(captured.getCarrierResponse()).isEqualTo(carrierResponse);
        assertThat(captured.getExpiresOn()).isNotNull();
    }

    @Test
    void saveSpotRates_shouldCalculateCorrectExpirationDate() {
        // Given
        String inttraCompanyId = "company-123";
        String carrierResponse = "{\"response\": \"data\"}";

        OffsetDateTime createdDate = OffsetDateTime.of(2024, 1, 15, 10, 30, 0, 0, ZoneOffset.UTC);
        Audit audit = createAudit(createdDate);

        SpotRates spotRates = createSpotRates("SR-002");

        // When
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);

        // Then
        verify(dynamoDBMapper).save(spotRatesDetailCaptor.capture());

        SpotRatesDetail captured = spotRatesDetailCaptor.getValue();
        Date expiresOn = captured.getExpiresOn();
        assertThat(expiresOn).isNotNull();

        // Convert to OffsetDateTime for comparison
        OffsetDateTime expiresOnDateTime = OffsetDateTime.ofInstant(expiresOn.toInstant(), ZoneOffset.UTC);
        OffsetDateTime expectedExpiration = createdDate.plusDays(400);

        // Allow 1 second difference for test execution time
        long diffInSeconds = Math.abs(ChronoUnit.SECONDS.between(expiresOnDateTime, expectedExpiration));
        assertThat(diffInSeconds).isLessThan(1);
    }

    @Test
    void saveSpotRates_shouldGenerateUniqueSpotRateKeys() {
        // Given
        String inttraCompanyId = "company-123";
        String carrierResponse = "{\"response\": \"data\"}";
        Audit audit = createAudit(OffsetDateTime.now(ZoneOffset.UTC));
        SpotRates spotRates = createSpotRates("SR-003");

        // When - save multiple times
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);

        // Then
        verify(dynamoDBMapper, times(3)).save(spotRatesDetailCaptor.capture());

        List<SpotRatesDetail> allCaptured = spotRatesDetailCaptor.getAllValues();
        assertThat(allCaptured).hasSize(3);

        // All keys should be unique
        Set<String> uniqueKeys = new HashSet<>();
        for (SpotRatesDetail detail : allCaptured) {
            uniqueKeys.add(detail.getSpotRateKey());
        }
        assertThat(uniqueKeys).hasSize(3);

        // All keys should be 32 characters (UUID without dashes)
        for (String key : uniqueKeys) {
            assertThat(key).hasSize(32);
            assertThat(key).doesNotContain("-");
        }
    }

    @Test
    void saveSpotRates_shouldSetAllFieldsCorrectly() {
        // Given
        String inttraCompanyId = "company-456";
        String carrierResponse = "{\"carrier\": \"data\"}";

        OffsetDateTime createdDate = OffsetDateTime.of(2024, 6, 20, 15, 45, 30, 0, ZoneOffset.UTC);
        Audit audit = Audit.builder()
                .createdBy("test-user")
                .createdDateUtc(createdDate)
                .lastModifiedBy("test-user")
                .lastModifiedDateUtc(createdDate)
                .build();

        SpotRates spotRates = SpotRates.builder()
                .spotRateId("SR-FULL")
                .carrierScac("MAEU")
                .carrierName("Maersk")
                .build();

        // When
        spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates);

        // Then
        verify(dynamoDBMapper).save(spotRatesDetailCaptor.capture());

        SpotRatesDetail captured = spotRatesDetailCaptor.getValue();
        assertThat(captured.getSpotRateKey()).matches("[a-f0-9]{32}");
        assertThat(captured.getSpotRateId()).isEqualTo("SR-FULL");
        assertThat(captured.getCarrierId()).isEqualTo("company-456");
        assertThat(captured.getAudit().getCreatedBy()).isEqualTo("test-user");
        assertThat(captured.getSpotRates().getCarrierScac()).isEqualTo("MAEU");
        assertThat(captured.getSpotRates().getCarrierName()).isEqualTo("Maersk");
        assertThat(captured.getCarrierResponse()).isEqualTo("{\"carrier\": \"data\"}");
    }

    // Helper methods
    private SpotRatesDetail createSpotRatesDetail(String spotRateKey, String spotRateId) {
        SpotRatesDetail detail = new SpotRatesDetail();
        detail.setSpotRateKey(spotRateKey);
        detail.setSpotRateId(spotRateId);
        detail.setCarrierId("carrier-123");
        detail.setExpiresOn(new Date());
        detail.setCarrierResponse("{\"test\": \"data\"}");
        detail.setAudit(createAudit(OffsetDateTime.now(ZoneOffset.UTC)));
        detail.setSpotRates(createSpotRates(spotRateId));
        return detail;
    }

    private Audit createAudit(OffsetDateTime createdDate) {
        return Audit.builder()
                .createdBy("test-user")
                .createdDateUtc(createdDate)
                .lastModifiedBy("test-user")
                .lastModifiedDateUtc(createdDate)
                .build();
    }

    private SpotRates createSpotRates(String spotRateId) {
        return SpotRates.builder()
                .spotRateId(spotRateId)
                .carrierScac("TEST")
                .carrierName("Test Carrier")
                .build();
    }
}

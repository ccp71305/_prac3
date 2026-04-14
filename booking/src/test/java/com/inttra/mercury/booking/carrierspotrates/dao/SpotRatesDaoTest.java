package com.inttra.mercury.booking.carrierspotrates.dao;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class SpotRatesDaoTest {

    DatabaseRepository<SpotRatesDetail, DefaultPartitionKey<String>> repository;
    SpotRatesDao spotRatesDao;

    @BeforeEach
    public void setUp() throws Exception {

        repository = mock(DatabaseRepository.class);

        when(repository.query(any(DefaultQuerySpec.class)))
            .thenReturn(Collections.singletonList(getSpotRatesDetail()));
        when(repository.save(any(SpotRatesDetail.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        spotRatesDao = new SpotRatesDao(repository);
    }

    @Test
    public void testSaveSpotRates() {
        // Given
        String inttraCompanyId = "test-inttra-company-id";
        String carrierResponse = "test-carrier-response";
        String spotRateId = "test-spot-rate-id";
       SpotRates spotRates = SpotRates.builder().
                spotRateId("test-spot-rate-id")
                .carrierScac("test-carrier-scac")
               .scheduleRates(Collections.emptyList())
               .carrierName("test-carrier-name")
                .build();
      
        Audit audit = Audit.builder().createdBy("test-user")
                .createdDateUtc(java.time.OffsetDateTime.now())
                .build();
        
        SpotRatesDetail spotRatesDetail = getSpotRatesDetail();
        spotRatesDetail.setAudit(audit);
        spotRatesDetail.setSpotRates(spotRates);

        // When
        Assertions.assertDoesNotThrow(() -> {
            spotRatesDao.saveSpotRates(inttraCompanyId, audit, carrierResponse, spotRates, spotRateId);
        });
        
    }
    
    @Test
    public void testFindByOfferKey() {
        // Given
        String offerKey = "test-spot-rate-key";

        // When
        List<SpotRatesDetail> result = spotRatesDao.findByOfferKey(offerKey);

        // Then
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals("test-spot-rate-id", result.get(0).getSpotRateId());
    }
    
    @Test
    public void testFindBySpotRateId() {
        // Given
        String spotRateId = "test-spot-rate-id";

        // When
        List<SpotRatesDetail> result = spotRatesDao.findBySpotRateId(spotRateId);

        // Then
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals("test-spot-rate-key", result.get(0).getSpotRateKey());
    }
   

    // Helper method to create object for testing
    private SpotRatesDetail getSpotRatesDetail() {
        SpotRatesDetail spotRatesDetail = new SpotRatesDetail();
        spotRatesDetail.setSpotRateKey("test-spot-rate-key");
        spotRatesDetail.setExpiresOn(new java.util.Date());
        spotRatesDetail.setCarrierId("test-carrier-id");
        spotRatesDetail.setSpotRateId("test-spot-rate-id");
        spotRatesDetail.setCarrierResponse("test-carrier-response");
        return spotRatesDetail;
    }
}

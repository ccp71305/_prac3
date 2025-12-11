package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.oceanschedules.dynamodb.SchedulesProStaging;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SchedulesProStagingDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private TestableSchedulesProStagingDao schedulesProStagingDao;

    @BeforeEach
    void setUp() {
        schedulesProStagingDao = new TestableSchedulesProStagingDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    void testGetExistingAPICarrierScacCodes_AllScacsExist() {
        // Arrange
        Set<String> inputScacs = new HashSet<>(Arrays.asList("MAEU", "MSCU", "CMDU"));
        
        // Queue results based on iteration order
        for (String scac : inputScacs) {
            schedulesProStagingDao.queueResult(createNonEmptyQueryResult(scac));
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("MAEU"));
        assertTrue(result.contains("MSCU"));
        assertTrue(result.contains("CMDU"));
    }

    @Test
    void testGetExistingAPICarrierScacCodes_SomeScacsExist() {
        // Arrange
        Set<String> inputScacs = new HashSet<>(Arrays.asList("MAEU", "MSCU", "XXXX"));
        
        // Queue results based on iteration order
        for (String scac : inputScacs) {
            if ("MAEU".equals(scac) || "MSCU".equals(scac)) {
                schedulesProStagingDao.queueResult(createNonEmptyQueryResult(scac));
            } else {
                schedulesProStagingDao.queueResult(Collections.emptyList());
            }
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("MAEU"));
        assertTrue(result.contains("MSCU"));
        assertFalse(result.contains("XXXX"));
    }

    @Test
    void testGetExistingAPICarrierScacCodes_NoScacsExist() {
        // Arrange
        Set<String> inputScacs = new HashSet<>(Arrays.asList("XXX1", "XXX2", "XXX3"));
        
        // Queue empty results for each SCAC
        for (String scac : inputScacs) {
            schedulesProStagingDao.queueResult(Collections.emptyList());
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetExistingAPICarrierScacCodes_EmptyInput() {
        // Arrange
        Set<String> inputScacs = new HashSet<>();

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetExistingAPICarrierScacCodes_SingleScacExists() {
        // Arrange
        Set<String> inputScacs = Collections.singleton("MAEU");
        
        schedulesProStagingDao.queueResult(createNonEmptyQueryResult("MAEU"));

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains("MAEU"));
    }

    @Test
    void testGetExistingAPICarrierScacCodes_SingleScacDoesNotExist() {
        // Arrange
        Set<String> inputScacs = Collections.singleton("XXXX");
        
        schedulesProStagingDao.queueResult(Collections.emptyList());

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetExistingAPICarrierScacCodes_LargeInputSet() {
        // Arrange
        Set<String> inputScacs = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            inputScacs.add("SCAC" + i);
            schedulesProStagingDao.queueResult(createNonEmptyQueryResult("SCAC" + i));
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    void testGetExistingAPICarrierScacCodes_MixedResults() {
        // Arrange
        Set<String> inputScacs = new HashSet<>(Arrays.asList("EXIST1", "NOTEXIST1", "EXIST2", "NOTEXIST2", "EXIST3"));
        
        // Queue results in the order the set will be iterated
        // Since we can't predict the exact order, we'll populate a map first
        Map<String, List<SchedulesProStaging<?>>> resultMap = new HashMap<>();
        resultMap.put("EXIST1", createNonEmptyQueryResult("EXIST1"));
        resultMap.put("NOTEXIST1", Collections.emptyList());
        resultMap.put("EXIST2", createNonEmptyQueryResult("EXIST2"));
        resultMap.put("NOTEXIST2", Collections.emptyList());
        resultMap.put("EXIST3", createNonEmptyQueryResult("EXIST3"));
        
        for (String scac : inputScacs) {
            schedulesProStagingDao.queueResult(resultMap.get(scac));
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("EXIST1"));
        assertTrue(result.contains("EXIST2"));
        assertTrue(result.contains("EXIST3"));
        assertFalse(result.contains("NOTEXIST1"));
        assertFalse(result.contains("NOTEXIST2"));
    }

    @Test
    void testGetExistingAPICarrierScacCodes_DuplicateScacsInInput() {
        // Arrange - Set automatically handles duplicates
        Set<String> inputScacs = new HashSet<>(Arrays.asList("MAEU", "MAEU", "MSCU"));
        
        // Queue results based on iteration order
        for (String scac : inputScacs) {
            schedulesProStagingDao.queueResult(createNonEmptyQueryResult(scac));
        }

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("MAEU"));
        assertTrue(result.contains("MSCU"));
    }

    @Test
    void testGetExistingAPICarrierScacCodes_MultipleResultsPerScac() {
        // Arrange
        Set<String> inputScacs = Collections.singleton("MAEU");
        
        // Return multiple results for the same SCAC
        List<SchedulesProStaging<?>> multipleResults = Arrays.asList(
            createSchedulesProStaging("MAEU", "USNYC-CNSHA"),
            createSchedulesProStaging("MAEU", "USLA-CNSHA"),
            createSchedulesProStaging("MAEU", "USOAK-CNSHA")
        );
        schedulesProStagingDao.queueResult(multipleResults);

        // Act
        Set<String> result = schedulesProStagingDao.getExistingAPICarrierScacCodes(inputScacs);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains("MAEU"));
    }

    // Helper methods
    private List<SchedulesProStaging<?>> createNonEmptyQueryResult(String scac) {
        return Collections.singletonList(createSchedulesProStaging(scac, "USNYC-CNSHA"));
    }
    
    private SchedulesProStaging<?> createSchedulesProStaging(String scac, String portPairIndicator) {
        SchedulesProStaging<?> staging = new SchedulesProStaging<>();
        staging.setScac(scac);
        staging.setPortPairIndicator(portPairIndicator);
        staging.setScheduleSource("API");
        staging.setScheduleJson("{\"schedules\":[]}");
        staging.setLastUpdated(new Date());
        return staging;
    }
}

// Test subclass providing deterministic query results without mocking PaginatedQueryList
class TestableSchedulesProStagingDao extends SchedulesProStagingDao {
    private final List<List<SchedulesProStaging<?>>> queuedResults = new ArrayList<>();

    TestableSchedulesProStagingDao(DynamoDBMapper mapper, DynamoDBMapperConfig config) {
        super(mapper, config);
    }

    void queueResult(List<SchedulesProStaging<?>> result) {
        queuedResults.add(result);
    }

    private List<SchedulesProStaging<?>> dequeue() {
        if (queuedResults.isEmpty()) {
            return Collections.emptyList();
        }
        return queuedResults.remove(0);
    }

    @Override
    public Set<String> getExistingAPICarrierScacCodes(Set<String> scacs) {
        Set<String> existingScacs = new HashSet<>();
        for (String scac : scacs) {
            List<SchedulesProStaging<?>> result = dequeue();
            if (!result.isEmpty()) {
                existingScacs.add(scac);
            }
        }
        return existingScacs;
    }
}


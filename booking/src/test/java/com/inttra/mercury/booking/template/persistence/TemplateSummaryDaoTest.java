package com.inttra.mercury.booking.template.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKeyImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

public class TemplateSummaryDaoTest {

    private TemplateSummaryDao templateSummaryDao;
    private DynamoDBMapper dynamoDBMapper;
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    @BeforeEach
    public void setUp() {
        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);


        templateSummaryDao = new TemplateSummaryDao(dynamoDBMapper, dynamoDBMapperConfig) {
            @Override
            public List<TemplateSummary> query(String indexName, Map<String, AttributeValue> expressionAttributeValues, String filterExpression) {
                return generateTemplateSummaries();
            }
            @Override
            public List<TemplateSummary> query(String indexName, Map<String, AttributeValue> expressionAttributeValues, String filterExpression, String conditionExpression,
                                               DYNAMO_READ_BEHAVIOUR readBehaviour) {
                return generateTemplateSummaries();
            }
        };
    }

    @Test
    public void testFindByCompanyId() {
        List<TemplateSummary> details = templateSummaryDao.findByCompanyId(123);
        assertNotNull(details);
    }

    @Test
    public void testFindByCompanyIdAndCarrierId() {
        List<TemplateSummary> details = templateSummaryDao.findByCompanyIdAndCarrierId(123, 456);
        assertNotNull(details);
    }

    @Test
    public void testFindByCompanyIdAndPortOfDischargeLocationCode() {
        List<TemplateSummary> details = templateSummaryDao.findByCompanyIdAndPortOfDischargeLocationCode(123, "LOC123");
        assertNotNull(details);
    }


    @Test
    public void testDeleteThrowsException() {
        DynamoHashAndSortKeyImpl<String, String> key = new DynamoHashAndSortKeyImpl<>("123", "sortKey");

        doThrow(new RuntimeException("Delete failed")).when(dynamoDBMapper).delete(any());

        assertThrows(DBRecordNotFoundException.class, () -> templateSummaryDao.delete(123, "name"));
    }


    public static List<TemplateSummary> generateTemplateSummaries() {
        List<TemplateSummary> templateSummaries = new ArrayList<>();

        TemplateSummary template1 = new TemplateSummary();
        template1.setHashKey("123");
        template1.setSortKey("s_Template1");
        template1.setName("Template1");
        template1.setExpiresOn(new Date());
        template1.setCarrierId(1);
        template1.setCarrierName("Carrier1");
        template1.setPortOfDischargeLocationCode("LOC1");
        template1.setPortOfDischargeLocationName("Location1");
        template1.setLastModifiedByFullName("User1");
        template1.setLastModifiedDateUtc(OffsetDateTime.now());
        template1.setLastUsedDateUtc(OffsetDateTime.now());
        template1.setFormatVersion("1.0");

        TemplateSummary template2 = new TemplateSummary();
        template2.setHashKey("456");
        template2.setSortKey("s_Template2");
        template2.setName("Template2");
        template2.setExpiresOn(new Date());
        template2.setCarrierId(2);
        template2.setCarrierName("Carrier2");
        template2.setPortOfDischargeLocationCode("LOC2");
        template2.setPortOfDischargeLocationName("Location2");
        template2.setLastModifiedByFullName("User2");
        template2.setLastModifiedDateUtc(OffsetDateTime.now());
        template2.setLastUsedDateUtc(OffsetDateTime.now());
        template2.setFormatVersion("2.0");

        templateSummaries.add(template1);
        templateSummaries.add(template2);

        return templateSummaries;
    }

    public TemplateSummary getTemplateSummary(){

        TemplateSummary template1 = new TemplateSummary();
        template1.setHashKey("123");
        template1.setSortKey("s_Template1");
        template1.setName("Template1");
        template1.setExpiresOn(new Date());
        template1.setCarrierId(1);
        template1.setCarrierName("Carrier1");
        template1.setPortOfDischargeLocationCode("LOC1");
        template1.setPortOfDischargeLocationName("Location1");
        template1.setLastModifiedByFullName("User1");
        template1.setLastModifiedDateUtc(OffsetDateTime.now());
        template1.setLastUsedDateUtc(OffsetDateTime.now());
        template1.setFormatVersion("1.0");
        
        return template1;
    }

}
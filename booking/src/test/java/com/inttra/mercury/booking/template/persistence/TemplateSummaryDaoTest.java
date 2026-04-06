package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class TemplateSummaryDaoTest {

    private TemplateSummaryDao templateSummaryDao;
    private DatabaseRepository<TemplateSummary, DefaultCompositeKey<String, String>> repository;

    @BeforeEach
    public void setUp() {
        repository = mock(DatabaseRepository.class);

        when(repository.query(any(DefaultQuerySpec.class)))
            .thenReturn(generateTemplateSummaries());

        templateSummaryDao = new TemplateSummaryDao(repository);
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
        doThrow(new RuntimeException("Delete failed")).when(repository).deleteById(any(DefaultCompositeKey.class));

        assertThrows(RuntimeException.class, () -> templateSummaryDao.delete(123, "name"));
    }

    @Test
    public void testDeleteSuccess() {
        doNothing().when(repository).deleteById(any(DefaultCompositeKey.class));
        assertDoesNotThrow(() -> templateSummaryDao.delete(123, "name"));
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
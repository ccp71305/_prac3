package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.manage.geography.model.Audit;
import com.inttra.mercury.manage.geography.model.ImportedFileDetails;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingAuditDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyStagingAuditServiceTest {

    @Mock
    private GeographyStagingAuditDao auditDao;

    private GeographyStagingAuditService auditService;

    @Before
    public void setUp() throws Exception {
        auditService = new GeographyStagingAuditService(auditDao);
    }

    @Test
    public void findGeographyStagingAudit() {
        Audit fileAudit = Audit.builder()
                .auditType("File")
                .importStatus("S3-Stored")
                .fileName("test.xlsx")
                .importFileLocation("/import/loc/test.xlsx")
                .build();

        when(auditDao.findGeographyStagingAudit(anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(fileAudit));

        List<Audit> results = auditService.findGeographyStagingAudit("File", "", "", "", 0, 0);
        Assert.assertNotNull(results);
        Assert.assertEquals(1, results.size());
        Assert.assertEquals(fileAudit, results.get(0));
        verify(auditDao, times(1)).findGeographyStagingAudit(anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt());
        verifyNoMoreInteractions(auditDao);
    }

    @Test
    public void addGeographyStagingAudit() {
        InttraPrincipal inttraPrincipal = mock(InttraPrincipal.class);
        when(inttraPrincipal.calcFullName()).thenReturn("James Bond");
        when(inttraPrincipal.getId()).thenReturn("007");
        auditService.addGeographyStagingAudit(inttraPrincipal,
                ImportedFileDetails.builder().fileName("test.xlsx").s3FileLocation("/loc/test.xlsx").build(),
                "S3-Saved");
        verify(auditDao, times(1)).addGeographyStagingAudit(any(Audit.class));
    }
}
package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ImportValidationServiceTest {

    @Mock
    private GeographyStagingDetailDao geographyStagingDetailDao;

    @Mock
    private ImportValidator importValidator;

    private ImportValidationService importValidationService;
    private GeographyStagingDetail detail1;
    private GeographyStagingDetail detail2;
    private GeographyStagingDetail detail3;
    private int BATCH_SIZE = 25;

    @Before
    public void setUp() {
        importValidationService = new ImportValidationService(geographyStagingDetailDao, importValidator);
        assignDetail();
    }

    private void assignDetail() {
        detail1 = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        detail2 = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();
         detail3 = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISONumericUNM49").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

    }

    @Test
    public void initiateValidation() throws InterruptedException {
        List<GeographyStagingDetail> geographyStagingDetails = Arrays.asList(detail1, detail2, detail3);
        when(geographyStagingDetailDao.getStagedGeographyStagingDetail(BATCH_SIZE)).thenReturn(geographyStagingDetails);
        when(importValidator.validate(detail1)).thenReturn(false);
        when(importValidator.validate(detail2)).thenReturn(true);
        when(importValidator.validate(detail3)).thenReturn(true);
        importValidationService.initiateValidation();
        Thread.sleep(1000);
        verify(geographyStagingDetailDao, atLeastOnce()).getStagedGeographyStagingDetail(BATCH_SIZE);
        verify(importValidator, atLeastOnce()).validate(detail1);
        verify(importValidator, atLeastOnce()).validate(detail2);
        verify(importValidator, atLeastOnce()).validate(detail3);
        verify(geographyStagingDetailDao, atLeastOnce()).updateValidationStatus(detail1);
        verify(geographyStagingDetailDao, atLeastOnce()).updateValidationStatus(detail2);
        verify(geographyStagingDetailDao, atLeastOnce()).updateValidationStatus(detail3);
    }
}
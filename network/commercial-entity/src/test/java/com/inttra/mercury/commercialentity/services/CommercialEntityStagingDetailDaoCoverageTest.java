package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailMapper;

@ExtendWith(MockitoExtension.class)
class CommercialEntityStagingDetailDaoCoverageTest {

    @Mock
    private CommercialEntityStagingDetailMapper mapper;

    private CommercialEntityStagingDetailDao dao;

    @BeforeEach
    void setUp() {
        dao = new CommercialEntityStagingDetailDao(mapper);
    }

    @Test
    void insertStagingDetail_delegatesToMapper() {
        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder().id(1).build();

        dao.insertStagingDetail(detail);

        verify(mapper).insertStagingDetail(detail);
    }

    @Test
    void getStagingDetails_buildsWrapperWithCounts() {
        List<CommercialEntityStagingDetail> results = Collections.singletonList(
                CommercialEntityStagingDetail.builder().id(101).build());
        when(mapper.getStagingDetails(9, EntityPartnerType.CommercialEntity, CommercialEntityImportStatus.FAILED, 20, 0))
                .thenReturn(results);
        when(mapper.getStagingDetailsTotalCount(9, EntityPartnerType.CommercialEntity)).thenReturn(13);

        CommercialEntityStagingDetails response = dao.getStagingDetails(
                9,
                EntityPartnerType.CommercialEntity,
                CommercialEntityImportStatus.FAILED,
                20,
                0);

        assertEquals(13, response.getTotalCount());
        assertEquals(1, response.getResultsCount());
        assertSame(results, response.getResults());
        verify(mapper).getStagingDetails(9, EntityPartnerType.CommercialEntity, CommercialEntityImportStatus.FAILED, 20, 0);
        verify(mapper).getStagingDetailsTotalCount(9, EntityPartnerType.CommercialEntity);
    }

    @Test
    void getAllStagingDetails_usesBatchSizeOneWhenTotalIsZero() {
        when(mapper.getStagingDetailsTotalCount(7, EntityPartnerType.CommercialEntity)).thenReturn(0);
        when(mapper.getStagingDetails(7, EntityPartnerType.CommercialEntity, null, 1, 0))
                .thenReturn(Collections.emptyList());

        List<CommercialEntityStagingDetail> result = dao.getAllStagingDetails(7, EntityPartnerType.CommercialEntity);

        assertTrue(result.isEmpty());
        verify(mapper).getStagingDetailsTotalCount(7, EntityPartnerType.CommercialEntity);
        verify(mapper).getStagingDetails(7, EntityPartnerType.CommercialEntity, null, 1, 0);
    }

    @Test
    void getAllStagingDetails_usesTotalAsBatchSizeWhenTotalIsPositive() {
        List<CommercialEntityStagingDetail> expected = Collections.singletonList(
                CommercialEntityStagingDetail.builder().id(11).build());
        when(mapper.getStagingDetailsTotalCount(7, EntityPartnerType.CommercialEntity)).thenReturn(3);
        when(mapper.getStagingDetails(7, EntityPartnerType.CommercialEntity, null, 3, 0)).thenReturn(expected);

        List<CommercialEntityStagingDetail> actual = dao.getAllStagingDetails(7, EntityPartnerType.CommercialEntity);

        assertSame(expected, actual);
        verify(mapper).getStagingDetailsTotalCount(7, EntityPartnerType.CommercialEntity);
        verify(mapper).getStagingDetails(7, EntityPartnerType.CommercialEntity, null, 3, 0);
    }

    @Test
    void hasAnyFailures_returnsTrueWhenFailedCountGreaterThanZero() {
        when(mapper.getFailedCount(5, EntityPartnerType.CommercialEntity)).thenReturn(2);

        assertTrue(dao.hasAnyFailures(5, EntityPartnerType.CommercialEntity));
        verify(mapper).getFailedCount(5, EntityPartnerType.CommercialEntity);
    }

    @Test
    void hasAnyFailures_returnsFalseWhenFailedCountIsZero() {
        when(mapper.getFailedCount(5, EntityPartnerType.CommercialEntity)).thenReturn(0);

        assertFalse(dao.hasAnyFailures(5, EntityPartnerType.CommercialEntity));
        verify(mapper).getFailedCount(5, EntityPartnerType.CommercialEntity);
    }

    @Test
    void updateStagingDetail_delegatesToMapper() {
        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder().id(1).build();

        dao.updateStagingDetail(detail);

        verify(mapper).updateStagingDetail(detail);
    }
}

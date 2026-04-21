package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.commercialentity.model.CommercialEntityFileStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileMapper;

@ExtendWith(MockitoExtension.class)
class CommercialEntityImportFileDaoCoverageTest {

    @Mock
    private CommercialEntityImportFileMapper mapper;

    private CommercialEntityImportFileDao dao;

    @BeforeEach
    void setUp() {
        dao = new CommercialEntityImportFileDao(mapper);
    }

    @Test
    void insertImportFile_delegatesToMapper() {
        CommercialEntityImportFile file = CommercialEntityImportFile.builder().fileName("ce.xlsx").build();

        dao.insertImportFile(file);

        verify(mapper).insertImportFile(file);
    }

    @Test
    void getImportFileById_returnsOptionalWhenFound() {
        CommercialEntityImportFile file = CommercialEntityImportFile.builder().fileId(12).build();
        when(mapper.getImportFileById(12)).thenReturn(file);

        Optional<CommercialEntityImportFile> result = dao.getImportFileById(12);

        assertTrue(result.isPresent());
        assertSame(file, result.get());
        verify(mapper).getImportFileById(12);
    }

    @Test
    void getImportFileById_returnsEmptyOptionalWhenNotFound() {
        when(mapper.getImportFileById(12)).thenReturn(null);

        Optional<CommercialEntityImportFile> result = dao.getImportFileById(12);

        assertFalse(result.isPresent());
        verify(mapper).getImportFileById(12);
    }

    @Test
    void getAllImportFiles_delegatesAndReturnsMapperResult() {
        List<CommercialEntityImportFile> expected = Collections.singletonList(
                CommercialEntityImportFile.builder().fileId(1).build());
        when(mapper.getAllImportFiles(EntityPartnerType.CommercialEntity, 25, 0)).thenReturn(expected);

        List<CommercialEntityImportFile> actual = dao.getAllImportFiles(EntityPartnerType.CommercialEntity, 25, 0);

        assertSame(expected, actual);
        verify(mapper).getAllImportFiles(EntityPartnerType.CommercialEntity, 25, 0);
    }

    @Test
    void getImportFilesTotalCount_delegatesAndReturnsMapperResult() {
        when(mapper.getImportFilesTotalCount(EntityPartnerType.CommercialEntity)).thenReturn(7);

        int totalCount = dao.getImportFilesTotalCount(EntityPartnerType.CommercialEntity);

        assertEquals(7, totalCount);
        verify(mapper).getImportFilesTotalCount(EntityPartnerType.CommercialEntity);
    }

    @Test
    void updateImportFileStatus_delegatesToMapper() {
        dao.updateImportFileStatus(10, CommercialEntityFileStatus.PROCESSING);

        verify(mapper).updateImportFileStatus(10, CommercialEntityFileStatus.PROCESSING);
    }
}

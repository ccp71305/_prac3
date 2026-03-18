package com.inttra.mercury.commercialentity.persistance;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.commercialentity.model.CommercialEntity;

@ExtendWith(MockitoExtension.class)
class CommercialEntityDaoTest {

    @Mock
    private CommercialEntityMapper commercialEntityMapper;

    private CommercialEntityDao commercialEntityDao;

    @BeforeEach
    void setUp() {
        commercialEntityDao = new CommercialEntityDao(commercialEntityMapper);
    }

    @Test
    void getCommercialEntity_returnsMapperResult() {
        CommercialEntity expected = new CommercialEntity();
        expected.setId(2);

        when(commercialEntityMapper.getCommercialEntity(2)).thenReturn(expected);

        CommercialEntity actual = commercialEntityDao.getCommercialEntity(2);

        assertSame(expected, actual);
        verify(commercialEntityMapper).getCommercialEntity(2);
    }
}

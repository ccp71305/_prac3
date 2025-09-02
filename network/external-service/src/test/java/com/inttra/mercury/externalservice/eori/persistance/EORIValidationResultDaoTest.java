package com.inttra.mercury.externalservice.eori.persistance;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.mapper.EORIValidationResultMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EORIValidationResultDaoTest {
    @Mock
    private EORIValidationResultMapper mapper;
    private EORIValidationResultDao dao;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        dao = new EORIValidationResultDao(mapper);
    }

    @Test
    public void testFindByEoriNumbers_DelegatesToMapper() {
        Set<String> eoriNumbers = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        Set<EORIDetails> expected = new HashSet<>(Arrays.asList(
                EORIDetails.builder().eoriNumber("EORI1").build(),
                EORIDetails.builder().eoriNumber("EORI2").build()
        ));
        when(mapper.findByEoriNumbers(eoriNumbers)).thenReturn(expected);

        Set<EORIDetails> result = dao.findByEoriNumbers(eoriNumbers);

        assertEquals(expected, result);
        verify(mapper).findByEoriNumbers(eoriNumbers);
    }

    @Test
    public void testFindByEoriNumbers_EmptySet() {
        Set<String> eoriNumbers = Collections.emptySet();
        when(mapper.findByEoriNumbers(eoriNumbers)).thenReturn(Collections.emptySet());

        Set<EORIDetails> result = dao.findByEoriNumbers(eoriNumbers);

        assertTrue(result.isEmpty());
        verify(mapper).findByEoriNumbers(eoriNumbers);
    }

    @Test
    public void testUpsert_DelegatesToMapper() {
        EORIDetails details = EORIDetails.builder().eoriNumber("EORI1").build();
        dao.upsert(details);
        verify(mapper).upsert(details);
    }
}

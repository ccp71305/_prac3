package com.inttra.mercury.externalservice.eori.persistance;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.mapper.EORIValidationResultMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EORIValidationResultDaoUnitTest {

    @Mock
    private EORIValidationResultMapper eoriValidationResultMapper;

    private EORIValidationResultDao uut;

    @BeforeEach
    void setUp() {
        uut = new EORIValidationResultDao(eoriValidationResultMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void findByEoriNumbers_withNullSet_returnsEmptySet() {
        when(eoriValidationResultMapper.findByEoriNumbers(null)).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEoriNumbers(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void findByEoriNumbers_withEmptySet_returnsEmptySet() {
        Set<String> eoriNumbers = new HashSet<>();
        when(eoriValidationResultMapper.findByEoriNumbers(eoriNumbers)).thenReturn(Collections.emptySet());
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEoriNumbers(eoriNumbers);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void findByEoriNumbers_withValidSet_returnsResults() {
        Set<String> eoriNumbers = new HashSet<>();
        eoriNumbers.add("GB123456789000");
        
        Set<EORIDetails> expectedResults = new HashSet<>();
        EORIDetails detail = EORIDetails.builder()
                .eoriNumber("GB123456789000")
                .valid(true)
                .message("Valid")
                .build();
        expectedResults.add(detail);
        
        when(eoriValidationResultMapper.findByEoriNumbers(eoriNumbers)).thenReturn(expectedResults);
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEoriNumbers(eoriNumbers);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void findByEoriNumbers_withNullMapperResult_returnsEmptySet() {
        Set<String> eoriNumbers = new HashSet<>();
        eoriNumbers.add("GB123456789000");
        
        when(eoriValidationResultMapper.findByEoriNumbers(eoriNumbers)).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEoriNumbers(eoriNumbers);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void upsert_withValidEntity_doesNotThrow() {
        EORIDetails entity = EORIDetails.builder()
                .eoriNumber("GB123456789000")
                .valid(true)
                .message("Valid")
                .build();
        
        doNothing().when(eoriValidationResultMapper).upsert(entity);
        
        assertDoesNotThrow(() -> {
            uut.upsert(entity);
        });
        
        verify(eoriValidationResultMapper, times(1)).upsert(entity);
    }

    @Test
    void upsert_withNullEntity_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.upsert(null);
        });
    }

    @Test
    void constructor_withNullMapper_doesNotThrow() {
        assertDoesNotThrow(() -> {
            new EORIValidationResultDao(null);
        });
    }

    @Test
    void findByEoriNumbers_withMultipleEoris_returnsResults() {
        Set<String> eoriNumbers = new HashSet<>();
        eoriNumbers.add("GB123456789000");
        eoriNumbers.add("DE987654321000");
        
        Set<EORIDetails> expectedResults = new HashSet<>();
        when(eoriValidationResultMapper.findByEoriNumbers(eoriNumbers)).thenReturn(expectedResults);
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEoriNumbers(eoriNumbers);
            assertNotNull(result);
        });
    }
}

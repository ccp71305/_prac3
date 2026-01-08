package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.SharedAlias;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SharedAliasInttraRepositoryUnitTest {

    @Mock
    private SharedAliasInttraMapper mapper;

    private SharedAliasInttraRepository uut;

    @BeforeEach
    void setUp() {
        uut = new SharedAliasInttraRepository(mapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void deactivateAllSharedAliasForCarrierCustomerPair_deactivatesSuccessfully() {
        doNothing().when(mapper).deActivateAllAliasForGivenPair(anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.deactivateAllSharedAliasForCarrierCustomerPair("company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(mapper).deActivateAllAliasForGivenPair("company1", "company2", BigDecimal.valueOf(100));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "company-id" })
    void deactivateAllSharedAliasForCarrierCustomerPair_stringBranch(String val) {
        doNothing().when(mapper).deActivateAllAliasForGivenPair(anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.deactivateAllSharedAliasForCarrierCustomerPair(val, "company2", BigDecimal.valueOf(100));
        });
    }

    @Test
    void activateSharedAliasForGivenCompanyPair_activatesSuccessfully() {
        doNothing().when(mapper).activateAllAliasForGivenPair(anyString(), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.activateSharedAliasForGivenCompanyPair("shared-alias", "company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(mapper).activateAllAliasForGivenPair("shared-alias", "company1", "company2", BigDecimal.valueOf(100));
    }

    @Test
    void getExistingAlias_returnsAliasWhenExists() {
        SharedAlias expected = new SharedAlias();
        expected.setAlias("existing-alias");
        
        when(mapper.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(expected);
        
        SharedAlias result = uut.getExistingAlias("existing-alias", "company1", "company2");
        
        assertNotNull(result);
        assertEquals("existing-alias", result.getAlias());
        verify(mapper).getExistingAlias("existing-alias", "company1", "company2");
    }

    @Test
    void getExistingAlias_returnsNullWhenNotExists() {
        when(mapper.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(null);
        
        SharedAlias result = uut.getExistingAlias("non-existing", "company1", "company2");
        
        assertNull(result);
        verify(mapper).getExistingAlias("non-existing", "company1", "company2");
    }

    @Test
    void createSharedAlias_createsSuccessfully() {
        when(mapper.getNextAliasSequenceNumber()).thenReturn(999L);
        doNothing().when(mapper).createSharedAlias(any(BigDecimal.class), anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.createSharedAlias("new-alias", true, "company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(mapper).getNextAliasSequenceNumber();
        verify(mapper).createSharedAlias(BigDecimal.valueOf(999), "new-alias", true, "company1", "company2", BigDecimal.valueOf(100));
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void createSharedAlias_booleanBranch(boolean val) {
        when(mapper.getNextAliasSequenceNumber()).thenReturn(999L);
        doNothing().when(mapper).createSharedAlias(any(BigDecimal.class), anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.createSharedAlias("new-alias", val, "company1", "company2", BigDecimal.valueOf(100));
        });
    }

    @Test
    void getAliasSequenceValue_returnsSequence() {
        when(mapper.getNextAliasSequenceNumber()).thenReturn(888L);
        
        BigDecimal result = uut.getAliasSequenceValue();
        
        assertEquals(BigDecimal.valueOf(888), result);
        verify(mapper).getNextAliasSequenceNumber();
    }

    @Test
    void deactivateSharedAlias_deactivatesSuccessfully() {
        doNothing().when(mapper).deactivateSharedAlias(anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.deactivateSharedAlias("company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(mapper).deactivateSharedAlias("company1", "company2", BigDecimal.valueOf(100));
    }

    @Test
    void getCompanySharedAliasCount_returnsCount() {
        when(mapper.getCompanySharedAliasCount(anyString(), anyString())).thenReturn(5);
        
        int result = uut.getCompanySharedAliasCount("company1", "shared-alias");
        
        assertEquals(5, result);
        verify(mapper).getCompanySharedAliasCount("company1", "shared-alias");
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 10 })
    void getCompanySharedAliasCount_intBranch(int val) {
        when(mapper.getCompanySharedAliasCount(anyString(), anyString())).thenReturn(val);
        
        assertDoesNotThrow(() -> {
            int result = uut.getCompanySharedAliasCount("company1", "shared-alias");
            assertEquals(val, result);
        });
    }
}

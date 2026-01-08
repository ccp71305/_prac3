package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.SharedAlias;
import com.inttra.mercury.alias.persistence.SharedAliasInttraRepository;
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
public class SharedAliasInttraServiceUnitTest {

    @Mock
    private SharedAliasInttraRepository sharedAliasInttraRepository;

    private SharedAliasInttraService uut;

    @BeforeEach
    void setUp() {
        uut = new SharedAliasInttraService(sharedAliasInttraRepository);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void saveSharedAlias_createsNewWhenNotExists() {
        when(sharedAliasInttraRepository.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(null);
        doNothing().when(sharedAliasInttraRepository).createSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair(anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair(anyString(), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.saveSharedAlias("new-alias", true, "company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(sharedAliasInttraRepository).getExistingAlias("new-alias", "company1", "company2");
        verify(sharedAliasInttraRepository).createSharedAlias("new-alias", true, "company1", "company2", BigDecimal.valueOf(100));
        verify(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair("company1", "company2", BigDecimal.valueOf(100));
        verify(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair("new-alias", "company1", "company2", BigDecimal.valueOf(100));
    }

    @Test
    void saveSharedAlias_activatesExistingWhenExists() {
        SharedAlias existingAlias = new SharedAlias();
        existingAlias.setAlias("existing-alias");
        
        when(sharedAliasInttraRepository.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(existingAlias);
        doNothing().when(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair(anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair(anyString(), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.saveSharedAlias("existing-alias", true, "company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(sharedAliasInttraRepository).getExistingAlias("existing-alias", "company1", "company2");
        verify(sharedAliasInttraRepository, never()).createSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        verify(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair("company1", "company2", BigDecimal.valueOf(100));
        verify(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair("existing-alias", "company1", "company2", BigDecimal.valueOf(100));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "alias-name" })
    void saveSharedAlias_stringBranch(String val) {
        when(sharedAliasInttraRepository.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(null);
        doNothing().when(sharedAliasInttraRepository).createSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair(anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair(anyString(), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.saveSharedAlias(val, true, "company1", "company2", BigDecimal.valueOf(100));
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void saveSharedAlias_booleanBranch(boolean val) {
        when(sharedAliasInttraRepository.getExistingAlias(anyString(), anyString(), anyString())).thenReturn(null);
        doNothing().when(sharedAliasInttraRepository).createSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).deactivateAllSharedAliasForCarrierCustomerPair(anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(sharedAliasInttraRepository).activateSharedAliasForGivenCompanyPair(anyString(), anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.saveSharedAlias("alias", val, "company1", "company2", BigDecimal.valueOf(100));
        });
    }

    @Test
    void deactivateSharedAlias_deactivatesSuccessfully() {
        doNothing().when(sharedAliasInttraRepository).deactivateSharedAlias(anyString(), anyString(), any(BigDecimal.class));
        
        assertDoesNotThrow(() -> {
            uut.deactivateSharedAlias("company1", "company2", BigDecimal.valueOf(100));
        });
        
        verify(sharedAliasInttraRepository).deactivateSharedAlias("company1", "company2", BigDecimal.valueOf(100));
    }

    @Test
    void companyHasSharedAlias_returnsTrueWhenExists() {
        when(sharedAliasInttraRepository.getCompanySharedAliasCount(anyString(), anyString())).thenReturn(1);
        
        boolean result = uut.companyHasSharedAlias("company1", "shared-alias");
        
        assertTrue(result);
        verify(sharedAliasInttraRepository).getCompanySharedAliasCount("company1", "shared-alias");
    }

    @Test
    void companyHasSharedAlias_returnsFalseWhenNotExists() {
        when(sharedAliasInttraRepository.getCompanySharedAliasCount(anyString(), anyString())).thenReturn(0);
        
        boolean result = uut.companyHasSharedAlias("company1", "shared-alias");
        
        assertFalse(result);
        verify(sharedAliasInttraRepository).getCompanySharedAliasCount("company1", "shared-alias");
    }

    @Test
    void companyHasSharedAlias_returnsTrueForMultipleAliases() {
        when(sharedAliasInttraRepository.getCompanySharedAliasCount(anyString(), anyString())).thenReturn(5);
        
        boolean result = uut.companyHasSharedAlias("company1", "shared-alias");
        
        assertTrue(result);
        verify(sharedAliasInttraRepository).getCompanySharedAliasCount("company1", "shared-alias");
    }
}

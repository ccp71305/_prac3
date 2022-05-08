package com.inttra.mercury.sharedAlias.service;

import com.inttra.mercury.alias.model.SharedAlias;
import com.inttra.mercury.alias.persistence.SharedAliasInttraRepository;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SharedAliasInttraServiceTest {

    private final static String SHARED_ALIAS = "alias007";
    private final static Boolean IS_DEFAULT_SHARED_ALIAS = Boolean.TRUE;
    private final static String CARRIER_ID = "1000";
    private final static String CUSTOMER_ID = "1001";
    private final static BigDecimal USER_ID = BigDecimal.valueOf(999);

    @Mock
    private SharedAliasInttraRepository sharedAliasInttraRepository;

    @InjectMocks
    private SharedAliasInttraService sharedAliasInttraService;

    @Before
    public void setUp() throws Exception {

     }

    @Test
    public void shouldCreateNewSharedAlias() {
        given(sharedAliasInttraRepository.getExistingAlias(any(),any(),any())).willReturn(null);

        sharedAliasInttraService.saveSharedAlias(SHARED_ALIAS, IS_DEFAULT_SHARED_ALIAS, CARRIER_ID, CUSTOMER_ID, USER_ID);

        verify(sharedAliasInttraRepository, times(1)).getExistingAlias(any(),any(),any());
        verify(sharedAliasInttraRepository, times(1)).createSharedAlias(any(),any(),any(),any(),any());
        verify(sharedAliasInttraRepository, times(1)).deactivateAllSharedAliasForCarrierCustomerPair(any(),any(),any());
        verify(sharedAliasInttraRepository, times(1)).activateSharedAliasForGivenCompanyPair(any(),any(),any(),any());
        verifyNoMoreInteractions(sharedAliasInttraRepository);

    }

    @Test
    public void shouldUpdateExistingSharedAlias() {
        given(sharedAliasInttraRepository.getExistingAlias(any(),any(),any()))
                .willReturn(SharedAlias.builder().alias(SHARED_ALIAS).build());

        sharedAliasInttraService.saveSharedAlias(SHARED_ALIAS, IS_DEFAULT_SHARED_ALIAS, CARRIER_ID, CUSTOMER_ID, USER_ID);

        verify(sharedAliasInttraRepository, times(1)).getExistingAlias(any(),any(),any());
        verify(sharedAliasInttraRepository, times(1)).deactivateAllSharedAliasForCarrierCustomerPair(any(),any(),any());
        verify(sharedAliasInttraRepository, times(1)).activateSharedAliasForGivenCompanyPair(any(),any(),any(),any());
        verifyNoMoreInteractions(sharedAliasInttraRepository);

    }
}

package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.SecurityContext;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceTest {

    @Mock
    private InttraCompanyService inttraCompanyService;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private ComplianceScreeningService complianceScreeningService;

    @Mock
    private GeographyService geographyService;

    private static SecurityContext securityContext;

    private CompanyService companyService;

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(12345).legacyUserId(12232).firstName("LoggedInUser").build());
    }

    @Before
    public void setUp() {
        companyService = new CompanyService(inttraCompanyService, mercuryCompanyService, complianceScreeningService, geographyService);
    }

    /**
     * Test Scan code update.
     * Scac code update is only limited to Networks.
     */
    @Test
    public void createOrUpdateNetworkIdentifier_scac() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("COMP_SCAC")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal , 101, identifier);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.scacCode));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier), eq(testNp));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService, geographyService);
    }

    /**
     * Government TaxId will be updated in both Networks and Legacy
     */
    @Test
    public void createOrUpdateNetworkIdentifier_governmentTaxtId() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("1292SSAS91192")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal , 101, identifier);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.governmentTaxId));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier), eq(testNp));
        verify(inttraCompanyService, times(1)).updateGovernmentTaxId(eq(inttraPrincipal), eq(identifier.getValue()), eq(802441));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService, geographyService);
    }
}
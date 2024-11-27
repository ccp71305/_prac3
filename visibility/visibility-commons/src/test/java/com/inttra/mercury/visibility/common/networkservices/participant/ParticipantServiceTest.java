package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipantServiceTest {
    private NetworkParticipant inttra = NetworkParticipant.builder()
            .inttraCompanyId("1000")
            .id(1)
            .name("INTTRA")
            .build();
    @Mock
    private ParticipantAliasService participantAliasService;
    @Mock
    private NetworkParticipantService networkParticipantService;
    private ParticipantService participantService;

    @BeforeEach
    public void setup() {
        when(networkParticipantService.getByInttraCompanyId("1000")).thenReturn(Optional.of(inttra));
        participantService = new ParticipantService(participantAliasService, networkParticipantService);
    }

    @Test
    public void missingInttra() {
        when(networkParticipantService.getByInttraCompanyId("1000")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, ()->new ParticipantService(participantAliasService, networkParticipantService));
    }

    @Test
    public void resolveAliasByInttraCompanyId() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId = "800231";
        NetworkParticipant company = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId)
                .id(Integer.parseInt(inttraCompanyId))
                .build();
        Alias companyAlias = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company.getInttraCompanyId()))
                .refId(company.getId())
                .active(true)
                .build();
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(List.of(companyAlias));
        when(networkParticipantService.getById(company.getId())).thenReturn(Optional.of(company));
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company, result.orElse(null));
    }

    @Test
    public void resolveAliasByInttraCompanyIdNonFound() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(Collections.emptyList());
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertTrue(result.isEmpty());
    }

    @Test
    public void inactiveResolveAliasByInttraCompanyId() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId = "800231";
        NetworkParticipant company = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId)
                .id(Integer.parseInt(inttraCompanyId))
                .build();
        Alias companyAlias = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company.getInttraCompanyId()))
                .refId(company.getId())
                .active(false)
                .build();
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(List.of(companyAlias));
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertNull(result.orElse(null));
    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeSetDefaultNotSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(true)
                .build();
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(List.of(companyAlias2, companyAlias1));
        when(networkParticipantService.getById(company2.getId())).thenReturn(Optional.of(company2));
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company2, result.orElse(null));
    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeNotSetDefaultSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(false)
                .defaultCompany(true)
                .build();
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(List.of(companyAlias1, companyAlias2));
        when(networkParticipantService.getById(company2.getId())).thenReturn(Optional.of(company2));
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company2, result.orElse(null));
    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeSetDefaultSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .prime(true)
                .defaultCompany(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(true)
                .defaultCompany(true)
                .build();
        when(networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId)).thenReturn(Optional.of(ownerCompany));
        when(participantAliasService.getByAliasName(alias, ownerCompany.getId())).thenReturn(List.of(companyAlias1, companyAlias2));
        when(networkParticipantService.getById(company1.getId())).thenReturn(Optional.of(company1));
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company1, result.orElse(null));

    }

    @Test
    public void stringValueForInttraCompanyId() {
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId("A");
        assertTrue(result.isEmpty());
    }

    @Test
    public void invalidIntegerValueForInttraCompanyId() {
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId("8383838383838383");
        assertTrue(result.isEmpty());
    }

    @Test
    public void thrwosNetworkServicesException() {
        String companyId = "808080";
        when(networkParticipantService.getByInttraCompanyId(companyId)).thenThrow(new NetworkServicesException("mocked error"));
        assertThrows(NetworkServicesException.class, ()-> participantService.getByInttraCompanyId(companyId));
    }

    @Test
    public void thrwosProcessingException() {
        String companyId = "808080";
        when(networkParticipantService.getByInttraCompanyId(companyId)).thenThrow(new ProcessingException("mocked error"));
        assertThrows(ProcessingException.class, ()-> participantService.getByInttraCompanyId(companyId));
    }

    @Test
    public void throwsWebApplicationException() {
        String companyId = "808080";
        when(networkParticipantService.getByInttraCompanyId(companyId)).thenThrow(new WebApplicationException("mocked error"));
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId(companyId);
        assertTrue(result.isEmpty());
    }
}

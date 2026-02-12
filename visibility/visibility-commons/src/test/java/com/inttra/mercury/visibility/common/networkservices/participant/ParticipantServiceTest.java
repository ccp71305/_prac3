package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.participant.model.SubModuleEntitlement;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipantServiceTest {
    private final NetworkParticipant inttra = NetworkParticipant.builder()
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
        assertThrows(IllegalArgumentException.class, () -> new ParticipantService(participantAliasService, networkParticipantService));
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
        assertThrows(NetworkServicesException.class, () -> participantService.getByInttraCompanyId(companyId));
    }

    @Test
    public void thrwosProcessingException() {
        String companyId = "808080";
        when(networkParticipantService.getByInttraCompanyId(companyId)).thenThrow(new ProcessingException("mocked error"));
        assertThrows(ProcessingException.class, () -> participantService.getByInttraCompanyId(companyId));
    }

    @Test
    public void throwsWebApplicationException() {
        String companyId = "808080";
        when(networkParticipantService.getByInttraCompanyId(companyId)).thenThrow(new WebApplicationException("mocked error"));
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId(companyId);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetByScacCode() {
        when(networkParticipantService.getByScacCode("CA20")).thenReturn(Optional.of(inttra));
        assertThat(participantService.getByScacCode("CA20")).isNotNull().isNotEmpty();

        doThrow(new WebApplicationException()).when(networkParticipantService).getByScacCode("CU20");
        assertThat(participantService.getByScacCode("CU20")).isNotNull().isEmpty();
    }

    @Test
    public void testGetByGlobalId() {
        when(networkParticipantService.getByGlobalId("123")).thenReturn(Optional.of(inttra));
        assertThat(participantService.getByGlobalId("123")).isNotNull().isNotEmpty();

        doThrow(new WebApplicationException()).when(networkParticipantService).getByGlobalId(eq("456"));
        assertThat(participantService.getByGlobalId("456")).isNotNull().isEmpty();
    }

    @Test
    public void testResolveCustomerRecipient() {
        when(participantAliasService.getByAliasName(eq("alias"), eq(1000))).thenReturn(List.of(Alias.builder().active(true).refId(1000).defaultCompany(true).build()));
        when(networkParticipantService.getById(eq(1000))).thenReturn(Optional.of(inttra));
        assertThat(participantService.resolveCustomerRecipient(1000, "alias")).isNotNull();
        verify(participantAliasService).getByAliasName(anyString(), anyInt());
        verify(networkParticipantService).getById(eq(1000));

        doThrow(new WebApplicationException()).when(participantAliasService).getByAliasName(eq("1001"), eq(1001));
        doReturn(Optional.of(NetworkParticipant.builder().build())).when(networkParticipantService).getByInttraCompanyId("1001");
        assertThat(participantService.resolveCustomerRecipient(1001, "1001")).isNotNull();
        verify(networkParticipantService).getByInttraCompanyId("1001");
        verify(participantAliasService, times(2)).getByAliasName(anyString(), anyInt());
        verify(networkParticipantService).getById(1000);
    }

    @Test
    public void testHasPremisumVisibility() {
        List<SubModuleEntitlement> subModuleEntitlements = new ArrayList<>();
        SubModuleEntitlement subModuleEntitlement = new SubModuleEntitlement();
        subModuleEntitlement.setSubModule("PremiumVisibility");
        subModuleEntitlements.add(subModuleEntitlement);
        doReturn(subModuleEntitlements).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, 1000, true);
        assertThat(participantService.hasPremiumVisibility(1000)).isTrue();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, 1000, true);
    }

    @Test
    public void testGetAliasForParticipant() {

        doReturn(Alias.builder().alias("123").build()).when(participantAliasService).getByParticipantId(eq(1), eq(2));
        assertThat(participantService.getAliasForParticipant(2, 1)).isNotNull();

        doThrow(new WebApplicationException()).when(participantAliasService).getByParticipantId(eq(3), eq(4));
        assertThat(participantService.getAliasForParticipant(4, 3)).isNull();
    }

    @Test
    public void testResolveInttraOwnedAlias() {
        when(participantAliasService.getByAliasName(eq("alias"), eq(1))).thenReturn(List.of(Alias.builder().active(true).refId(1000).defaultCompany(true).build()));
        when(networkParticipantService.getById(eq(1000))).thenReturn(Optional.of(inttra));
        assertThat(participantService.resolveInttraOwnedAlias("alias")).isNotNull();
        verify(participantAliasService).getByAliasName(anyString(), anyInt());
        verify(networkParticipantService).getById(eq(1000));
    }

    @Test
    public void testExceptionCaseGetById() {
        doThrow(new WebApplicationException()).when(networkParticipantService).getById(eq(1000));
        assertThat(participantService.getById(1000)).isNotNull().isEmpty();
    }

    @Test
    public void testResolveInboundAliasByOwnerId() {
        NetworkParticipant p1 = NetworkParticipant.builder().id(3).build();
        Alias a1 = Alias.builder().alias("a1").ownerId(1).refId(2).defaultCompany(false).active(true).build();
        Alias a2 = Alias.builder().alias("a2").ownerId(1).refId(3).defaultCompany(true).active(true).build();
        Alias a3 = Alias.builder().alias("a3").ownerId(1).refId(4).defaultCompany(false).active(true).build();

        doReturn(Collections.emptyList()).when(participantAliasService).getByAliasName(eq("a1"), eq(1));
        doReturn(List.of(a1, a2, a3)).when(participantAliasService).getByAliasName(eq("a2"), eq(1));
        doThrow(new WebApplicationException()).when(participantAliasService).getByAliasName(eq("a3"), eq(1));
        doReturn(Optional.of(p1)).when(networkParticipantService).getById(eq(3));

        Optional<NetworkParticipant> optionalNetworkParticipant = participantService.resolveInboundAliasByOwnerId(1, "a1");
        assertThat(optionalNetworkParticipant).isNotNull().isEmpty();

        optionalNetworkParticipant = participantService.resolveInboundAliasByOwnerId(1, "a1");
        assertThat(optionalNetworkParticipant).isNotNull().isEmpty();

        optionalNetworkParticipant = participantService.resolveInboundAliasByOwnerId(1, "a2");
        assertThat(optionalNetworkParticipant).isNotNull().isNotEmpty().contains(p1);

        optionalNetworkParticipant = participantService.resolveInboundAliasByOwnerId(1, "a3");
        assertThat(optionalNetworkParticipant).isNotNull().isEmpty();
    }

    @Test
    public void testHasCargoVisibility_whenCompanyIdIs1000_shouldReturnTrue() {
        // Given: companyId is 1000 (INTTRA)

        // When
        boolean result = participantService.hasCargoVisibility(1000);

        // Then
        assertThat(result).isTrue();
        // Verify that no call is made to networkParticipantService since 1000 returns early
        verify(networkParticipantService, times(0)).getCompanySubmoduleEntitlements(eq(ModuleType.ContainerEvent), eq(1000), eq(true));
    }

    @Test
    public void testHasCargoVisibility_whenCompanyIdIsNull_shouldReturnFalse() {
        // Given: companyId is null

        // When
        boolean result = participantService.hasCargoVisibility(null);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService, times(0)).getCompanySubmoduleEntitlements(eq(ModuleType.ContainerEvent), anyInt(), eq(true));
    }

    @Test
    public void testHasCargoVisibility_whenCompanyIdIsZero_shouldReturnFalse() {
        // Given: companyId is 0

        // When
        boolean result = participantService.hasCargoVisibility(0);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService, times(0)).getCompanySubmoduleEntitlements(eq(ModuleType.ContainerEvent), anyInt(), eq(true));
    }

    @Test
    public void testHasCargoVisibility_whenCompanyIdIsNegative_shouldReturnFalse() {
        // Given: companyId is negative

        // When
        boolean result = participantService.hasCargoVisibility(-5);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService, times(0)).getCompanySubmoduleEntitlements(eq(ModuleType.ContainerEvent), anyInt(), eq(true));
    }

    @Test
    public void testHasCargoVisibility_whenSubModuleEntitlementsIsNull_shouldReturnFalse() {
        // Given: getCompanySubmoduleEntitlements returns null
        Integer companyId = 2000;
        doReturn(null).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);

        // When
        boolean result = participantService.hasCargoVisibility(companyId);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
    }

    @Test
    public void testHasCargoVisibility_whenSubModuleEntitlementsIsEmpty_shouldReturnFalse() {
        // Given: getCompanySubmoduleEntitlements returns empty list
        Integer companyId = 2000;
        doReturn(Collections.emptyList()).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);

        // When
        boolean result = participantService.hasCargoVisibility(companyId);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
    }

    @Test
    public void testHasCargoVisibility_whenCargoVisibilityEntitlementExists_shouldReturnTrue() {
        // Given: company has CargoVisibility entitlement
        Integer companyId = 2000;
        List<SubModuleEntitlement> subModuleEntitlements = new ArrayList<>();
        SubModuleEntitlement cargoVisibility = new SubModuleEntitlement();
        cargoVisibility.setSubModule("CargoVisibility");
        subModuleEntitlements.add(cargoVisibility);
        doReturn(subModuleEntitlements).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);

        // When
        boolean result = participantService.hasCargoVisibility(companyId);

        // Then
        assertThat(result).isTrue();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
    }

    @Test
    public void testHasCargoVisibility_whenCargoVisibilityEntitlementDoesNotExist_shouldReturnFalse() {
        // Given: company has other entitlements but not CargoVisibility
        Integer companyId = 2000;
        List<SubModuleEntitlement> subModuleEntitlements = new ArrayList<>();
        SubModuleEntitlement otherEntitlement = new SubModuleEntitlement();
        otherEntitlement.setSubModule("SomeOtherModule");
        subModuleEntitlements.add(otherEntitlement);
        doReturn(subModuleEntitlements).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);

        // When
        boolean result = participantService.hasCargoVisibility(companyId);

        // Then
        assertThat(result).isFalse();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
    }

    @Test
    public void testHasCargoVisibility_whenMultipleEntitlementsIncludingCargoVisibility_shouldReturnTrue() {
        // Given: company has multiple entitlements including CargoVisibility
        Integer companyId = 2000;
        List<SubModuleEntitlement> subModuleEntitlements = new ArrayList<>();

        SubModuleEntitlement otherEntitlement1 = new SubModuleEntitlement();
        otherEntitlement1.setSubModule("PremiumVisibility");
        subModuleEntitlements.add(otherEntitlement1);

        SubModuleEntitlement cargoVisibility = new SubModuleEntitlement();
        cargoVisibility.setSubModule("CargoVisibility");
        subModuleEntitlements.add(cargoVisibility);

        SubModuleEntitlement otherEntitlement2 = new SubModuleEntitlement();
        otherEntitlement2.setSubModule("AnotherModule");
        subModuleEntitlements.add(otherEntitlement2);

        doReturn(subModuleEntitlements).when(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);

        // When
        boolean result = participantService.hasCargoVisibility(companyId);

        // Then
        assertThat(result).isTrue();
        verify(networkParticipantService).getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
    }
}

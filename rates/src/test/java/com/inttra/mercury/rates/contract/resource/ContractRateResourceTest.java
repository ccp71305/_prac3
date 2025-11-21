package com.inttra.mercury.rates.contract.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.contract.model.inttra.ContractRate;
import com.inttra.mercury.rates.contract.service.ContractRateService;
import com.inttra.mercury.rates.contract.service.ISOContainerToTmContainer;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContractRateResourceTest {

    @Mock
    private ContractRateService contractRateService;

    @Mock
    private ISOContainerToTmContainer isoContainerToTmContainer;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private ContractRateResource resource;

    @BeforeEach
    void setUp() {
        resource = new ContractRateResource(contractRateService, isoContainerToTmContainer);
    }

    @Test
    void search_shouldReturnContractRates_whenValidParameters() throws Exception {
        // Given
        Integer companyId = 12345;
        String commodity = "ELECTRONICS";
        String containers = "2x40HC";
        String origin = "USNYC";
        String destination = "CNSHA";

        List<ContractRate> expectedRates = new ArrayList<>();
        ContractRate rate = new ContractRate();
        expectedRates.add(rate);

        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(companyId);
        when(contractRateService.getRates(companyId, commodity, containers, origin, destination))
                .thenReturn(expectedRates);

        // When
        List<ContractRate> result = resource.search(securityContext, commodity, containers, origin, destination);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(contractRateService).getRates(companyId, commodity, containers, origin, destination);
    }

    @Test
    void search_shouldThrowWebApplicationException_whenCompanyIdIsNull() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(null);
        when(principal.getId()).thenReturn("123");

        // When/Then
        assertThatThrownBy(() -> resource.search(securityContext, "commodity", "2x40HC", "USNYC", "CNSHA"))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Could not find INTTRA Company ID for current user");
    }

    @Test
    void search_shouldHandleNullCommodity() throws Exception {
        // Given
        Integer companyId = 12345;
        String containers = "2x40HC";
        String origin = "USNYC";
        String destination = "CNSHA";

        List<ContractRate> expectedRates = new ArrayList<>();

        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(companyId);
        when(contractRateService.getRates(eq(companyId), eq(null), anyString(), anyString(), anyString()))
                .thenReturn(expectedRates);

        // When
        List<ContractRate> result = resource.search(securityContext, null, containers, origin, destination);

        // Then
        assertThat(result).isNotNull();
        verify(contractRateService).getRates(companyId, null, containers, origin, destination);
    }

    @Test
    void listIsoContainerCodes_shouldReturnContainerTypes() throws Exception {
        // Given
        Set<ContainerType> expectedTypes = new HashSet<>();
        ContainerType type = new ContainerType();
        type.setTypeCode("40HC");
        expectedTypes.add(type);

        when(isoContainerToTmContainer.getIsoContainerCodes()).thenReturn(expectedTypes);

        // When
        Set<ContainerType> result = resource.listIsoContainerCodes(securityContext);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(isoContainerToTmContainer).getIsoContainerCodes();
    }

    @Test
    void listIsoContainerCodes_shouldReturnEmptySet_whenNoContainerTypes() throws Exception {
        // Given
        Set<ContainerType> expectedTypes = new HashSet<>();
        when(isoContainerToTmContainer.getIsoContainerCodes()).thenReturn(expectedTypes);

        // When
        Set<ContainerType> result = resource.listIsoContainerCodes(securityContext);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }
}

package com.inttra.mercury.externalservice.divisions.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.externalservice.divisions.model.Division;
import com.inttra.mercury.externalservice.divisions.service.DivisionsService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.Principal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DivisionsResourceUnitTest {

    @Mock
    private DivisionsService externalDivisionsService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @InjectMocks
    private DivisionsResource divisionsResource;

    @Test
    void getDivisions_success() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getAllRoles()).thenReturn(Set.of("NETWORK_ADMIN"));
        when(externalDivisionsService.getDivisions(9001, 9999))
            .thenReturn(List.of(Division.builder().inttraCompanyId(1234).name("Primary").build()));

        List<Division> result = divisionsResource.getDivisions(securityContext, 9001, 9999);

        assertEquals(1, result.size());
        assertEquals(1234, result.get(0).getInttraCompanyId());
        verify(externalDivisionsService).getDivisions(9001, 9999);
    }

    @Test
    void getDivisions_serviceThrowsBadRequest() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getAllRoles()).thenReturn(Set.of("NETWORK_ADMIN"));
        when(externalDivisionsService.getDivisions(9001, 9999))
                .thenThrow(new BadRequestException("invalid"));

        assertThrows(BadRequestException.class,
                () -> divisionsResource.getDivisions(securityContext, 9001, 9999));
    }

    @Test
    void getDivisions_nonInttraCaller_throwsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(inttraPrincipal.getAllRoles()).thenReturn(Set.of("NETWORK_ADMIN"));

        assertThrows(WebApplicationException.class,
                () -> divisionsResource.getDivisions(securityContext, 9001, 9999));

        verify(externalDivisionsService, never()).getDivisions(9001, 9999);
    }

    @Test
    void getDivisions_nullSecurityContext_throwsForbidden() {
        assertThrows(WebApplicationException.class,
                () -> divisionsResource.getDivisions(null, 9001, 9999));

        verify(externalDivisionsService, never()).getDivisions(9001, 9999);
    }

    @Test
    void getDivisions_nonInttraPrincipal_throwsForbidden() {
        Principal nonInttraPrincipal = () -> "test-user";
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        assertThrows(WebApplicationException.class,
                () -> divisionsResource.getDivisions(securityContext, 9001, 9999));

        verify(externalDivisionsService, never()).getDivisions(9001, 9999);
    }

    @Test
    void getDivisions_wtgInternalRole_success() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getAllRoles()).thenReturn(Set.of("WTG_INTERNAL"));
        when(externalDivisionsService.getDivisions(9001, 9999))
                .thenReturn(List.of(Division.builder().inttraCompanyId(2222).name("WTG Internal Division").build()));

        List<Division> result = divisionsResource.getDivisions(securityContext, 9001, 9999);

        assertEquals(1, result.size());
        assertEquals(2222, result.get(0).getInttraCompanyId());
        verify(externalDivisionsService).getDivisions(9001, 9999);
    }

    @Test
    void getDivisions_companyMatchesButRoleMissing_throwsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getAllRoles()).thenReturn(Set.of("COMPANY_USER_ADMIN"));

        assertThrows(WebApplicationException.class,
                () -> divisionsResource.getDivisions(securityContext, 9001, 9999));

        verify(externalDivisionsService, never()).getDivisions(9001, 9999);
    }
}
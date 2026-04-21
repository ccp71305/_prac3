package com.inttra.mercury.commercialentity.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.invocation.Invocation;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityExportRequest;
import com.inttra.mercury.commercialentity.services.CommercialEntityService;
import com.inttra.mercury.commercialentity.util.CommercialEntityValidationHelper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@ExtendWith(MockitoExtension.class)
class CommercialEntityResourceTest {

    @Mock
    private CommercialEntityService commercialEntityService;

    private CommercialEntityValidationHelper commercialEntityValidationHelper;

    @Mock
    private SecurityContext securityContext;

    private CommercialEntityResource resource;

    @BeforeEach
    void setUp() {
        commercialEntityValidationHelper = new CommercialEntityValidationHelper();
        resource = new CommercialEntityResource(commercialEntityService, commercialEntityValidationHelper);
    }

    @Test
        void getCommercialEntity_throwsNotFound_whenPrincipalIsNotInttraCompanyAndServiceReturnsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntity(securityContext, 1));

            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
            verify(commercialEntityService).getCommercialEntity(1);
    }

    @Test
    void getCommercialEntity_throwsBadRequest_whenIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntity(securityContext, 0));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).getCommercialEntity(any());
    }

    @Test
    void getCommercialEntity_throwsBadRequest_whenIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntity(securityContext, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).getCommercialEntity(any());
    }

    @Test
    void getCommercialEntity_throwsNotFound_whenServiceReturnsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityService.getCommercialEntity(99)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntity(securityContext, 99));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService).getCommercialEntity(99);
    }

    @Test
    void getCommercialEntity_returnsEntity_whenFound() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);

        when(commercialEntityService.getCommercialEntity(10)).thenReturn(expected);

        CommercialEntity actual = resource.getCommercialEntity(securityContext, 10);

        assertSame(expected, actual);
        verify(commercialEntityService).getCommercialEntity(10);
    }

    @Test
    void searchCommercialEntity_delegatesAllFiltersToService() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        invokeSearchCommercialEntity(1000, "  Acme  ", "  US  ", "  Oakland  ");

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityService.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(1000, "Acme", "US", "Oakland"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_returnsServiceResult() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        List<CommercialEntity> expected = Arrays.asList(new CommercialEntity(), new CommercialEntity());
        when(commercialEntityService.searchCommercialEntity(any(), any(), any(), any())).thenReturn(expected);

        List<CommercialEntity> actual = invokeSearchCommercialEntity(1000, "Acme", "US", "Oakland");

        assertSame(expected, actual);
    }

    @Test
    void searchCommercialEntity_trimsBlankStringsToNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        invokeSearchCommercialEntity(null, "   ", "   ", "   ");

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "searchCommercialEntity");
        assertNotNull(invocation, "Expected CommercialEntityService.searchCommercialEntity to be invoked");
        assertEquals(Arrays.asList(null, null, null, null), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchContracts_delegatesFiltersToService() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        invokeSearchContracts("  Carrier Contract  ");

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "searchContracts");
        assertNotNull(invocation,
            "Expected CommercialEntityService.searchContracts(String) to be invoked");
        assertEquals(Arrays.asList("Carrier Contract"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchContracts_returnsServiceResult() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        List<CommercialEntityContract> expected = Arrays.asList(new CommercialEntityContract(),
                new CommercialEntityContract());
        when(commercialEntityService.searchContracts(any())).thenReturn(expected);

        List<CommercialEntityContract> actual = invokeSearchContracts("Carrier");

        assertSame(expected, actual);
    }

    @Test
    void searchContracts_throwsBadRequest_whenAllFiltersAreBlank() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeSearchContracts("   "));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).searchContracts(any());
    }

    @Test
    void mapCompanies_delegatesCommercialEntityIdAndPayloadToService() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithNetworkParticipants();
        commercialEntity.setId(77);

        invokeMapCompanies(77, commercialEntity);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "mapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityService.mapCompanies(Integer, CommercialEntity) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    @Test
    void mapCompanies_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));
        CommercialEntity commercialEntity = buildCommercialEntityWithNetworkParticipants();
        commercialEntity.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 77, commercialEntity));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenCommercialEntityIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithNetworkParticipants();
        commercialEntity.setId(0);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 0, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenCommercialEntityIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithNetworkParticipants();
        commercialEntity.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, null, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenPayloadIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 77, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenPathIdDoesNotMatchPayloadId() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithNetworkParticipants();
        commercialEntity.setId(99);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantsIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setNetworkParticipants(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantsIsEmpty() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setNetworkParticipants(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.mapCompanies(securityContext, 77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_returnsServiceResult() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntity payload = buildCommercialEntityWithNetworkParticipants();
        payload.setId(77);
        CommercialEntity expected = new CommercialEntity();
        expected.setId(77);
        when(commercialEntityService.mapCompanies(eq(77), eq(payload), any(InttraPrincipal.class))).thenReturn(expected);

        CommercialEntity actual = resource.mapCompanies(securityContext, 77, payload);

        assertSame(expected, actual);
        verify(commercialEntityService).mapCompanies(eq(77), eq(payload), eq(principal));
    }

    @Test
    void mapCompanies_deduplicatesNetworkParticipantsById_beforeDelegatingToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildCommercialEntityWithDuplicateNetworkParticipants();
        payload.setId(77);
        CommercialEntity expected = new CommercialEntity();
        expected.setId(77);
        when(commercialEntityService.mapCompanies(eq(77), eq(payload), any(InttraPrincipal.class))).thenReturn(expected);

        CommercialEntity actual = resource.mapCompanies(securityContext, 77, payload);

        assertSame(expected, actual);
        assertEquals(2, payload.getNetworkParticipants().size());
        assertEquals(Integer.valueOf(1001), payload.getNetworkParticipants().get(0).getId());
        assertEquals(Integer.valueOf(1002), payload.getNetworkParticipants().get(1).getId());
        assertTrue(payload.getNetworkParticipants().stream().map(NetworkParticipant::getId).distinct().count() == 2);
        verify(commercialEntityService).mapCompanies(eq(77), eq(payload), eq(principal));
    }

    // -------------------------------------------------------------------------
    // mapContracts — Red-phase tests (PUT /{commercialEntityId}/mapContracts)
    // -------------------------------------------------------------------------

    @Test
    void mapContracts_delegatesCommercialEntityIdAndPayloadToService() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithContracts();
        commercialEntity.setId(77);

        invokeMapContracts(77, commercialEntity);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "mapContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityService.mapContracts(Integer, CommercialEntity, InttraPrincipal) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    @Test
    void mapContracts_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));
        CommercialEntity commercialEntity = buildCommercialEntityWithContracts();
        commercialEntity.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenCommercialEntityIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithContracts();
        commercialEntity.setId(0);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(0, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenCommercialEntityIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithContracts();
        commercialEntity.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(null, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenPayloadIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenPathIdDoesNotMatchPayloadId() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildCommercialEntityWithContracts();
        commercialEntity.setId(99);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenContractsIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setContracts(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_throwsBadRequest_whenContractsIsEmpty() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setContracts(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void mapContracts_forwardsPrincipalToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntity payload = buildCommercialEntityWithContracts();
        payload.setId(77);

        invokeMapContracts(77, payload);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "mapContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityService.mapContracts(Integer, CommercialEntity, InttraPrincipal) to be invoked");
        assertSame(principal, invocation.getArgument(2));
    }

    @Test
    void mapContracts_deduplicatesContractsById_beforeDelegatingToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildCommercialEntityWithDuplicateContracts();
        payload.setId(77);
        CommercialEntity expected = new CommercialEntity();
        expected.setId(77);
        when(commercialEntityService.mapContracts(eq(77), eq(payload), any(InttraPrincipal.class))).thenReturn(expected);

        CommercialEntity actual = resource.mapContracts(securityContext, 77, payload);

        assertSame(expected, actual);
        assertEquals(2, payload.getContracts().size());
        assertEquals(Integer.valueOf(901), payload.getContracts().get(0).getId());
        assertEquals(Integer.valueOf(902), payload.getContracts().get(1).getId());
        verify(commercialEntityService).mapContracts(eq(77), eq(payload), eq(principal));
    }

    @Test
    void demapCompanies_delegatesCommercialEntityIdAndNetworkParticipantIdToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        invokeDemapCompanies(77, 1001);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "demapCompanies");
        assertNotNull(invocation,
            "Expected CommercialEntityService.demapCompanies(Integer, Integer, InttraPrincipal) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(1001), invocation.getArgument(1));
        assertSame(principal, invocation.getArgument(2));
    }

    @Test
    void demapCompanies_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 1001));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenCommercialEntityIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(0, 1001));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenCommercialEntityIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(null, 1001));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenNetworkParticipantIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 0));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenNetworkParticipantIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_returnsServiceResult() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntity expected = new CommercialEntity();
        expected.setId(77);
        when(commercialEntityService.demapCompanies(77, 1001, principal)).thenReturn(expected);

        CommercialEntity actual = invokeDemapCompanies(77, 1001);

        assertSame(expected, actual);
        verify(commercialEntityService).demapCompanies(77, 1001, principal);
    }

    @Test
    void demapContracts_delegatesCommercialEntityIdAndContractIdToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        invokeDemapContracts(77, 901);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "demapContracts");
        assertNotNull(invocation,
            "Expected CommercialEntityService.demapContracts(Integer, Integer, InttraPrincipal) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(901), invocation.getArgument(1));
        assertSame(principal, invocation.getArgument(2));
    }

    @Test
    void demapContracts_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapContracts(77, 901));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapContracts(any(), any(), any());
    }

    @Test
    void demapContracts_throwsBadRequest_whenCommercialEntityIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapContracts(0, 901));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapContracts(any(), any(), any());
    }

    @Test
    void demapContracts_throwsBadRequest_whenCommercialEntityIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapContracts(null, 901));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapContracts(any(), any(), any());
    }

    @Test
    void demapContracts_throwsBadRequest_whenContractIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapContracts(77, 0));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapContracts(any(), any(), any());
    }

    @Test
    void demapContracts_throwsBadRequest_whenContractIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapContracts(77, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).demapContracts(any(), any(), any());
    }

    @Test
    void demapContracts_returnsServiceResult() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntity expected = new CommercialEntity();
        expected.setId(77);
        when(commercialEntityService.demapContracts(77, 901, principal)).thenReturn(expected);

        CommercialEntity actual = invokeDemapContracts(77, 901);

        assertSame(expected, actual);
        verify(commercialEntityService).demapContracts(77, 901, principal);
    }

    @Test
    void createCommercialEntity_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, buildValidCommercialEntity()));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenCommercialEntityIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenCompanyLegalNameIsBlank() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setCompanyLegalName("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_normalizesTopLevelFields_beforeDelegatingToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setCompanyLegalName("  Acme Corp  ");
        commercialEntity.setEnterpriseCode("  ENT-123  ");
        commercialEntity.setTaxId("  TAX-456  ");
        commercialEntity.setStatus("  active  ");
        commercialEntity.setAdditionalInfo("  Some details  ");

        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);
        when(commercialEntityService.createCommercialEntity(eq(commercialEntity), eq(principal))).thenReturn(expected);

        CommercialEntity actual = resource.createCommercialEntity(securityContext, commercialEntity);

        assertSame(expected, actual);
        assertEquals("Acme Corp", commercialEntity.getCompanyLegalName());
        assertEquals("ENT-123", commercialEntity.getEnterpriseCode());
        assertEquals("TAX-456", commercialEntity.getTaxId());
        assertEquals("Active", commercialEntity.getStatus());
        assertEquals("Some details", commercialEntity.getAdditionalInfo());
        verify(commercialEntityService).createCommercialEntity(eq(commercialEntity), eq(principal));
    }

    @Test
    void createCommercialEntity_normalizesWhitespaceOnlyOptionalFieldsToNull() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setEnterpriseCode("   ");
        commercialEntity.setTaxId("   ");
        commercialEntity.setAdditionalInfo("   ");

        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);
        when(commercialEntityService.createCommercialEntity(eq(commercialEntity), eq(principal))).thenReturn(expected);

        CommercialEntity actual = resource.createCommercialEntity(securityContext, commercialEntity);

        assertSame(expected, actual);
        assertEquals(null, commercialEntity.getEnterpriseCode());
        assertEquals(null, commercialEntity.getTaxId());
        assertEquals(null, commercialEntity.getAdditionalInfo());
        verify(commercialEntityService).createCommercialEntity(eq(commercialEntity), eq(principal));
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenCompanyLegalNameLengthExceeds256() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setCompanyLegalName("A".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenEnterpriseCodeLengthExceeds256() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setEnterpriseCode("E".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenTaxIdLengthExceeds256() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setTaxId("T".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenAdditionalInfoLengthExceeds1024() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setAdditionalInfo("I".repeat(1025));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenStatusIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setStatus("Unknown");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenAddressesAreMissing() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setAddresses(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenAddressesIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setAddresses(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenContactsAreMissing() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setContacts(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenContactsIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setContacts(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_throwsBadRequest_whenContactEmailFormatIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.getContacts().get(0).setContactEmail("invalid-email");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.createCommercialEntity(securityContext, commercialEntity));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntity(any(), any());
    }

    @Test
    void createCommercialEntity_returnsServiceResult_whenPayloadIsValid() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity commercialEntity = buildValidCommercialEntity();
        commercialEntity.setStatus("active");

        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);
        expected.setCompanyLegalName("Acme Corp");
        when(commercialEntityService.createCommercialEntity(eq(commercialEntity), eq(principal))).thenReturn(expected);

        CommercialEntity actual = resource.createCommercialEntity(securityContext, commercialEntity);

        assertSame(expected, actual);
        assertEquals("Active", commercialEntity.getStatus());
        verify(commercialEntityService).createCommercialEntity(eq(commercialEntity), eq(principal));
    }

    @Test
    void createCommercialEntityContract_delegatesPayloadAndPrincipalToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntityContract contract = buildCommercialEntityContract();

        invokeCreateCommercialEntityContract(contract);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "createCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityService.createCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to be invoked");
        assertSame(contract, invocation.getArgument(0));
        assertSame(principal, invocation.getArgument(1));
    }

    @Test
    void createCommercialEntityContract_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(buildCommercialEntityContract()));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenContractPayloadIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_returnsServiceResult_andNormalizesPayload_whenValid() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("  CN-1001  ");
        contract.setContractStatus("inactive");
        contract.setEndDate(null);

        CommercialEntityContract expected = new CommercialEntityContract();
        expected.setId(501);
        when(commercialEntityService.createCommercialEntityContract(eq(contract), eq(principal))).thenReturn(expected);

        CommercialEntityContract actual = invokeCreateCommercialEntityContract(contract);

        assertSame(expected, actual);
        assertEquals("CN-1001", contract.getContractNumber());
        assertEquals("Inactive", contract.getContractStatus());
        verify(commercialEntityService).createCommercialEntityContract(eq(contract), eq(principal));
    }

    @Test
    void createCommercialEntityContract_returnsServiceResult_whenEndDateIsAfterStartDate() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntityContract contract = buildCommercialEntityContract();
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + 86_400_000L);
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);

        CommercialEntityContract expected = new CommercialEntityContract();
        expected.setId(777);
        when(commercialEntityService.createCommercialEntityContract(eq(contract), eq(principal))).thenReturn(expected);

        CommercialEntityContract actual = invokeCreateCommercialEntityContract(contract);

        assertSame(expected, actual);
        verify(commercialEntityService).createCommercialEntityContract(eq(contract), eq(principal));
    }

    // -------------------------------------------------------------------------
    // updateCommercialEntityContract — Red-phase tests (PUT /contract)
    // -------------------------------------------------------------------------

    @Test
    void updateCommercialEntityContract_delegatesPayloadAndPrincipalToService() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        CommercialEntityContract contract = buildCommercialEntityContract();

        invokeUpdateCommercialEntityContract(contract);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "updateCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityService.updateCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to be invoked");
        assertSame(contract, invocation.getArgument(0));
        assertSame(principal, invocation.getArgument(1));
    }

    @Test
    void updateCommercialEntityContract_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(buildCommercialEntityContract()));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractPayloadIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_normalizesPayload_whenValid() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("  CN-2001  ");
        contract.setContractStatus("inactive");
        contract.setEndDate(null);

        invokeUpdateCommercialEntityContract(contract);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "updateCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityService.updateCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to be invoked");
        assertSame(contract, invocation.getArgument(0));
        assertSame(principal, invocation.getArgument(1));
        assertEquals("CN-2001", contract.getContractNumber());
        assertEquals("Inactive", contract.getContractStatus());
    }

    @Test
    void updateCommercialEntityContract_delegates_whenEndDateIsAfterStartDate() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntityContract contract = buildCommercialEntityContract();
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + 86_400_000L);
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);

        invokeUpdateCommercialEntityContract(contract);

        Invocation invocation = findInvocationByMethodName(commercialEntityService, "updateCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityService.updateCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to be invoked");
        assertSame(contract, invocation.getArgument(0));
        assertSame(principal, invocation.getArgument(1));
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractStatusIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractStatus("Paused");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractNumberIsBlank() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractNumberLengthExceeds256() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("A".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenStartDateIsMissing() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setStartDate(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenEndDateIsNotGreaterThanStartDate() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        Date startDate = new Date();
        contract.setStartDate(startDate);
        contract.setEndDate(startDate);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setId(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractIdIsNotPositive() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setId(0);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenContractStatusIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractStatus("Paused");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenContractNumberIsBlank() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenContractNumberLengthExceeds256() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setContractNumber("A".repeat(257));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenStartDateIsMissing() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setStartDate(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenEndDateIsNotGreaterThanStartDate() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract contract = buildCommercialEntityContract();
        Date startDate = new Date();
        contract.setStartDate(startDate);
        contract.setEndDate(startDate);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).createCommercialEntityContract(any(), any());
    }

    @Test
    void getCommercialEntityContract_throwsNotFound_whenPrincipalIsNotInttraCompanyAndServiceReturnsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntityContract(securityContext, 1));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService).getCommercialEntityContract(1);
    }

    @Test
    void getCommercialEntityContract_throwsBadRequest_whenContractIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntityContract(securityContext, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).getCommercialEntityContract(any());
    }

    @Test
    void getCommercialEntityContract_throwsBadRequest_whenContractIdIsInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntityContract(securityContext, 0));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService, never()).getCommercialEntityContract(any());
    }

    @Test
    void getCommercialEntityContract_throwsNotFound_whenServiceReturnsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityService.getCommercialEntityContract(99)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.getCommercialEntityContract(securityContext, 99));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityService).getCommercialEntityContract(99);
    }

    @Test
    void getCommercialEntityContract_returnsServiceResult_whenContractExists() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        CommercialEntityContract expected = buildCommercialEntityContract();
        expected.setId(99);
        when(commercialEntityService.getCommercialEntityContract(99)).thenReturn(expected);

        CommercialEntityContract actual = resource.getCommercialEntityContract(securityContext, 99);

        assertSame(expected, actual);
        verify(commercialEntityService).getCommercialEntityContract(99);
    }

    // -------------------------------------------------------------------------
    // exportCommercialEntityData - Red-phase tests (PUT /export)
    // -------------------------------------------------------------------------

    @Test
    void exportCommercialEntityData_throwsForbidden_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeExportCommercialEntityData(new CommercialEntityExportRequest(Arrays.asList(1, 2))));

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void exportCommercialEntityData_returnsExcelAttachment_andDelegatesToService() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        List<Integer> commercialEntityIds = Arrays.asList(1, 2, 3);
        CommercialEntityExportRequest exportRequest = new CommercialEntityExportRequest(commercialEntityIds);

        Response response = invokeExportCommercialEntityData(exportRequest);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        assertNotNull(response.getHeaderString("Content-Disposition"));
        assertTrue(response.getHeaderString("Content-Disposition").startsWith("attachment; filename=CommercialEntityExport-"));
        assertTrue(response.getHeaderString("Content-Disposition").endsWith(".xlsx"));
        Invocation invocation = findInvocationByMethodName(commercialEntityService, "getCommercialEntityDataToExport");
        assertNotNull(invocation,
                "Expected CommercialEntityService.getCommercialEntityDataToExport() to be invoked");
        assertEquals(commercialEntityIds, invocation.getArgument(0));
    }

    private static InttraPrincipal principalWithCompanyId(Integer companyId) {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setCompanyId(companyId);
        return principal;
    }

    private static CommercialEntity buildValidCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setCompanyLegalName("Acme Corp");
        commercialEntity.setStatus("Active");

        commercialEntity.setAddresses(Arrays.asList(
                buildAddress("Billing", true),
                buildAddress("Ship_To", true)));

        commercialEntity.setContacts(Collections.singletonList(buildContact("Business", true, "business@acme.com")));
        return commercialEntity;
    }

    private static CommercialEntity buildCommercialEntityWithNetworkParticipants() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setNetworkParticipants(Arrays.asList(buildNetworkParticipant(1001), buildNetworkParticipant(1002)));
        return commercialEntity;
    }

    private static CommercialEntity buildCommercialEntityWithDuplicateNetworkParticipants() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setNetworkParticipants(Arrays.asList(
                buildNetworkParticipant(1001),
                buildNetworkParticipant(1001),
                buildNetworkParticipant(1002)));
        return commercialEntity;
    }

    private static CommercialEntityAddress buildAddress(String addressType, boolean isPrimary) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet("123 Main St");
        address.setCity("Oakland");
        address.setStateProvinceSubdivision("CA");
        address.setPostalCode("94607");
        address.setCountry("US");
        address.setAddressType(addressType);
        address.setPrimary(isPrimary);
        return address;
    }

    private static CommercialEntityContact buildContact(String contactType, boolean isPrimary, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail(email);
        contact.setContactType(contactType);
        contact.setPrimary(isPrimary);
        return contact;
    }

    private static NetworkParticipant buildNetworkParticipant(int id) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        return networkParticipant;
    }

    private static CommercialEntityContract buildCommercialEntityContract() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(999);
        contract.setContractNumber("CN-1001");
        contract.setContractName("Carrier Contract");
        contract.setContractStatus("ACTIVE");
        contract.setStartDate(new Date());
        return contract;
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntity> invokeMapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity) {
        try {
            Method method = CommercialEntityResource.class.getMethod("mapCompanies", SecurityContext.class,
                    Integer.class, CommercialEntity.class);
            return (List<CommercialEntity>) method.invoke(resource, securityContext, commercialEntityId, commercialEntity);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.mapCompanies(SecurityContext, Integer, CommercialEntity) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.mapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.mapCompanies threw checked exception", cause);
        }
    }

    private CommercialEntity invokeDemapCompanies(Integer commercialEntityId, Integer networkParticipantId) {
        try {
            Method method = CommercialEntityResource.class.getMethod("demapCompanies", SecurityContext.class,
                    Integer.class, Integer.class);
            return (CommercialEntity) method.invoke(resource, securityContext, commercialEntityId, networkParticipantId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.demapCompanies(SecurityContext, Integer, Integer) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.demapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.demapCompanies threw checked exception", cause);
        }
    }

    private CommercialEntity invokeDemapContracts(Integer commercialEntityId, Integer contractId) {
        try {
            Method method = CommercialEntityResource.class.getMethod("demapContracts", SecurityContext.class,
                    Integer.class, Integer.class);
            return (CommercialEntity) method.invoke(resource, securityContext, commercialEntityId, contractId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.demapContracts(SecurityContext, Integer, Integer) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.demapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.demapContracts threw checked exception", cause);
        }
    }

    private CommercialEntityContract invokeCreateCommercialEntityContract(CommercialEntityContract contract) {
        try {
            Method method = CommercialEntityResource.class.getMethod("createCommercialEntityContract",
                    SecurityContext.class, CommercialEntityContract.class);
            return (CommercialEntityContract) method.invoke(resource, securityContext, contract);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.createCommercialEntityContract(SecurityContext, CommercialEntityContract) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.createCommercialEntityContract", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.createCommercialEntityContract threw checked exception", cause);
        }
    }

    private CommercialEntityContract invokeUpdateCommercialEntityContract(CommercialEntityContract contract) {
        try {
            Method method = CommercialEntityResource.class.getMethod("updateCommercialEntityContract",
                    SecurityContext.class, CommercialEntityContract.class);
            return (CommercialEntityContract) method.invoke(resource, securityContext, contract);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.updateCommercialEntityContract(SecurityContext, CommercialEntityContract) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.updateCommercialEntityContract", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.updateCommercialEntityContract threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntity> invokeSearchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {
        try {
            Method method = CommercialEntityResource.class.getMethod("searchCommercialEntity", SecurityContext.class,
                    Integer.class, String.class, String.class, String.class);
            return (List<CommercialEntity>) method.invoke(resource, securityContext, inttraCompanyId, companyLegalName,
                    country, city);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.searchCommercialEntity(SecurityContext, Integer, String, String, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.searchCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.searchCommercialEntity threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
        private List<CommercialEntityContract> invokeSearchContracts(String contractNameOrNumber) {
        try {
            Method method = CommercialEntityResource.class.getMethod("searchContracts", SecurityContext.class,
                String.class);
            return (List<CommercialEntityContract>) method.invoke(resource, securityContext, contractNameOrNumber);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                "Expected CommercialEntityResource.searchContracts(SecurityContext, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.searchContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.searchContracts threw checked exception", cause);
        }
    }

    private CommercialEntity invokeMapContracts(Integer commercialEntityId, CommercialEntity commercialEntity) {
        try {
            Method method = CommercialEntityResource.class.getMethod("mapContracts", SecurityContext.class,
                    Integer.class, CommercialEntity.class);
            return (CommercialEntity) method.invoke(resource, securityContext, commercialEntityId, commercialEntity);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.mapContracts(SecurityContext, Integer, CommercialEntity) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.mapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.mapContracts threw checked exception", cause);
        }
    }

    private static CommercialEntity buildCommercialEntityWithContracts() {
        CommercialEntity commercialEntity = new CommercialEntity();
        CommercialEntityContract contract = buildCommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));
        return commercialEntity;
    }

    private static CommercialEntity buildCommercialEntityWithDuplicateContracts() {
        CommercialEntity commercialEntity = new CommercialEntity();

        CommercialEntityContract contractOne = buildCommercialEntityContract();
        contractOne.setId(901);
        CommercialEntityContract contractOneDuplicate = buildCommercialEntityContract();
        contractOneDuplicate.setId(901);
        CommercialEntityContract contractTwo = buildCommercialEntityContract();
        contractTwo.setId(902);

        commercialEntity.setContracts(Arrays.asList(contractOne, contractOneDuplicate, contractTwo));
        return commercialEntity;
    }

    // =========================================================================
    // editCommercialEntity — Red-phase tests (PUT /{commercialEntityId})
    // =========================================================================

    @Test
    void editCommercialEntity_throwsUnauthorized_whenPrincipalIsNotInttraCompany() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenCommercialEntityIdIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(null, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenCommercialEntityIdIsLessThanOne() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(0);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(0, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenPathIdDoesNotMatchPayloadId() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(99);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenPayloadIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenAddressesIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setAddresses(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenAddressesIsEmpty() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setAddresses(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenContactsIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setContacts(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenContactsIsEmpty() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setContacts(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(77, payload));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verifyNoInteractions(commercialEntityService);
    }

    @Test
    void editCommercialEntity_normalizesWhitespaceOnlyOptionalFieldsToNull() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setEnterpriseCode("   ");
        payload.setTaxId("   ");
        payload.setAdditionalInfo("   ");
        payload.setStatus("  active  ");

        invokeEditCommercialEntity(77, payload);

        assertEquals(null, payload.getEnterpriseCode());
        assertEquals(null, payload.getTaxId());
        assertEquals(null, payload.getAdditionalInfo());
        assertEquals("Active", payload.getStatus());
        verify(commercialEntityService).editCommercialEntity(eq(77), eq(payload), eq(principal));
    }

    @Test
    void editCommercialEntity_delegatesToService_withAddressInsertAndUpdate() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getAddresses().get(0).setId(null);       // Insert
        payload.getAddresses().get(1).setId(1002);       // Update

        invokeEditCommercialEntity(77, payload);

        verify(commercialEntityService).editCommercialEntity(eq(77), eq(payload), eq(principal));
    }

    @Test
    void editCommercialEntity_delegatesToService_withContactInsertAndUpdate() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        CommercialEntityContact newContact = buildContact("Technical", true, "tech@acme.com");
        newContact.setId(null);
        CommercialEntityContact existingContact = buildContact("Business", true, "business@acme.com");
        existingContact.setId(2001);
        payload.setContacts(Arrays.asList(newContact, existingContact));

        invokeEditCommercialEntity(77, payload);

        verify(commercialEntityService).editCommercialEntity(eq(77), eq(payload), eq(principal));
    }

    @Test
    void editCommercialEntity_returnsServiceResult() {
        InttraPrincipal principal = principalWithCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);

        CommercialEntity expected = buildValidCommercialEntity();
        expected.setId(77);
        expected.setCompanyLegalName("Updated Acme Corp");
        when(commercialEntityService.editCommercialEntity(eq(77), eq(payload), eq(principal))).thenReturn(expected);

        CommercialEntity actual = invokeEditCommercialEntity(77, payload);

        assertSame(expected, actual);
        assertEquals("Updated Acme Corp", actual.getCompanyLegalName());
        verify(commercialEntityService).editCommercialEntity(eq(77), eq(payload), eq(principal));
    }

    private CommercialEntity invokeEditCommercialEntity(Integer commercialEntityId, CommercialEntity commercialEntity) {
        try {
            Method method = CommercialEntityResource.class.getMethod("editCommercialEntity",
                    SecurityContext.class, Integer.class, CommercialEntity.class);
            return (CommercialEntity) method.invoke(resource, securityContext, commercialEntityId, commercialEntity);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.editCommercialEntity(SecurityContext, Integer, CommercialEntity) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.editCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.editCommercialEntity threw checked exception", cause);
        }
    }

    private Response invokeExportCommercialEntityData(CommercialEntityExportRequest exportRequest) {
        try {
            Method method = CommercialEntityResource.class.getMethod("exportCommercialEntityData",
                    SecurityContext.class, CommercialEntityExportRequest.class);
            return (Response) method.invoke(resource, securityContext, exportRequest);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityResource.exportCommercialEntityData(SecurityContext, CommercialEntityExportRequest) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityResource.exportCommercialEntityData", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityResource.exportCommercialEntityData threw checked exception", cause);
        }
    }

    private static Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}







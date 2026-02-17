package com.inttra.mercury.participantaddon.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.service.ParticipantAddOnsService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ParticipantAddOnsResourceTest {

    @Mock
    private ParticipantAddOnsService participantAddOnsService;
    @Mock
    private SecurityContext securityContext;
    @Mock
    private InttraPrincipal inttraPrincipal;

    private ParticipantAddOnsResource resource;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        resource = new ParticipantAddOnsResource(participantAddOnsService);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        // Default to INTTRA_COMPANY_ID as Integer for all tests unless overridden
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
    }

    @Test
    void addParticipantAddOn_success() {
        ParticipantAddOn input = new ParticipantAddOn();
        when(participantAddOnsService.saveParticipantAddOn(any(), any())).thenReturn(input);
        // INTTRA_COMPANY_ID is already set in setUp as String
        ParticipantAddOn result = resource.addParticipantAddOn(securityContext, input);
        assertNotNull(result);
        verify(participantAddOnsService).saveParticipantAddOn(eq(input), eq(inttraPrincipal));
    }

    @Test
    void addParticipantAddOn_unauthorized() {
        ParticipantAddOn input = new ParticipantAddOn();
        when(inttraPrincipal.getCompanyId()).thenReturn(123); // Not INTTRA_COMPANY_ID
        assertThrows(WebApplicationException.class, () -> resource.addParticipantAddOn(securityContext, input));
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withAddOnType_andInttraCompanyId_found() {
        when(participantAddOnsService.getParticipantAddOnType(anyString())).thenReturn(new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, null, null, null, null));
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsService.findParticipantAddOnsByCompanyIdAndAddOnType(anyInt(), anyInt())).thenReturn(addOn);
        List<ParticipantAddOn> result = resource.getParticipantAddOnsbyAddOnType(1, "TYPE", null);
        assertEquals(1, result.size());
        assertSame(addOn, result.get(0));
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withAddOnType_andNetworkParticipantId_found() {
        when(participantAddOnsService.getParticipantAddOnType(anyString())).thenReturn(new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, null, null, null, null));
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsService.findParticipantAddOnsByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(addOn);
        List<ParticipantAddOn> result = resource.getParticipantAddOnsbyAddOnType(null, "TYPE", 2);
        assertEquals(1, result.size());
        assertSame(addOn, result.get(0));
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withAddOnType_notFound_returnsEmptyList() {
        when(participantAddOnsService.getParticipantAddOnType(anyString())).thenReturn(new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, null, null, null, null));
        when(participantAddOnsService.findParticipantAddOnsByCompanyIdAndAddOnType(anyInt(), anyInt())).thenReturn(null);
        List<ParticipantAddOn> result = resource.getParticipantAddOnsbyAddOnType(1, "TYPE", null);
        assertTrue(result.isEmpty());
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withAddOnType_invalidType() {
        when(participantAddOnsService.getParticipantAddOnType(anyString())).thenReturn(null);
        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.getParticipantAddOnsbyAddOnType(1, "BADTYPE", null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), ex.getResponse().getStatus());
    }

    @Test
    void getParticipantAddOnsbyAddOnType_missingAllParams_throwsBadRequest() {
        assertThrows(WebApplicationException.class, () -> resource.getParticipantAddOnsbyAddOnType(null, null, null));
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withoutAddOnType_returnsList() {
        List<ParticipantAddOn> mockList = List.of(new ParticipantAddOn(), new ParticipantAddOn());
        when(participantAddOnsService.findParticipantAddOns(any(), any())).thenReturn(mockList);
        List<ParticipantAddOn> result = resource.getParticipantAddOnsbyAddOnType(1, null, null);
        assertEquals(2, result.size());
    }

    @Test
    void getParticipantAddOnsbyAddOnType_withoutAddOnType_returnsEmptyList() {
        when(participantAddOnsService.findParticipantAddOns(any(), any())).thenReturn(Collections.emptyList());
        List<ParticipantAddOn> result = resource.getParticipantAddOnsbyAddOnType(1, null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void deleteParticipantAddon_success() {
        doNothing().when(participantAddOnsService).deleteByNetworkParticipantIdAndAddOnId(anyInt(), anyString(), any());
        Response result = resource.deleteParticipantAddon(securityContext, 123, "TYPE");
        assertNotNull(result);
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), result.getStatus());
        verify(participantAddOnsService).deleteByNetworkParticipantIdAndAddOnId(123, "TYPE", inttraPrincipal);
    }

    @Test
    void deleteParticipantAddon_missingNetworkParticipantId() {
        assertThrows(WebApplicationException.class, () -> resource.deleteParticipantAddon(securityContext, null, "TYPE"));
    }

    @Test
    void deleteParticipantAddon_missingAddOnType() {
        assertThrows(WebApplicationException.class, () -> resource.deleteParticipantAddon(securityContext, 123, null));
    }

    @Test
    void deleteParticipantAddon_zeroNetworkParticipantId() {
        assertThrows(WebApplicationException.class, () -> resource.deleteParticipantAddon(securityContext, 0, "TYPE"));
    }

    // UPDATE tests
    @Test
    void updateParticipantAddOn_success() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .status("ACTIVE")
                .build();
        ParticipantAddOn updated = ParticipantAddOn.builder()
                .id(1)
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .status("ACTIVE")
                .build();
        when(participantAddOnsService.updateParticipantAddOn(anyInt(), any(), any())).thenReturn(updated);

        ParticipantAddOn result = resource.updateParticipantAddOn(securityContext, 123, input);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("ACTIVE", result.getStatus());
        verify(participantAddOnsService).updateParticipantAddOn(eq(123), eq(input), eq(inttraPrincipal));
    }

    @Test
    void updateParticipantAddOn_unauthorized() {
        when(inttraPrincipal.getCompanyId()).thenReturn(2000); // Not INTTRA_COMPANY_ID
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .build();

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    @Test
    void updateParticipantAddOn_nullParticipantAddOn() {
        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, null));
    }

    @Test
    void updateParticipantAddOn_nullNetworkParticipantId() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .addOnType("TYPE1")
                .build();

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, null, input));
    }

    @Test
    void updateParticipantAddOn_zeroNetworkParticipantId() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .addOnType("TYPE1")
                .build();

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 0, input));
    }

    @Test
    void updateParticipantAddOn_nullAddOnType() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .build();

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    @Test
    void updateParticipantAddOn_emptyAddOnType() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("")
                .build();

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    @Test
    void updateParticipantAddOn_notFound() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .build();
        when(participantAddOnsService.updateParticipantAddOn(anyInt(), any(), any()))
                .thenThrow(new WebApplicationException("ParticipantAddOn not found", Response.Status.NOT_FOUND));

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    @Test
    void updateParticipantAddOn_noStatusChange() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .status("ENROLLED")
                .build();
        when(participantAddOnsService.updateParticipantAddOn(anyInt(), any(), any()))
                .thenThrow(new WebApplicationException("No status change detected. Status is already: ENROLLED", Response.Status.BAD_REQUEST));

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    @Test
    void updateParticipantAddOn_declinedWithoutStatusReason() {
        ParticipantAddOn input = ParticipantAddOn.builder()
                .networkParticipantId(123)
                .addOnType("TYPE1")
                .status("DECLINED")
                .attributes(new java.util.ArrayList<>())
                .build();
        when(participantAddOnsService.updateParticipantAddOn(anyInt(), any(), any()))
                .thenThrow(new WebApplicationException("StatusReason is required when changing status to DECLINED", Response.Status.BAD_REQUEST));

        assertThrows(WebApplicationException.class, 
                () -> resource.updateParticipantAddOn(securityContext, 123, input));
    }

    // Add more tests as needed for edge cases, error handling, etc.
}
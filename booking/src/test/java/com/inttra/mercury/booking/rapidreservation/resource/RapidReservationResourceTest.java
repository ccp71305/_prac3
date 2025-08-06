package com.inttra.mercury.booking.rapidreservation.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.service.RapidReservationService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RapidReservationResourceTest {

    private RapidReservationService rapidReservationService;
    private RapidReservationResource resource;
    private SecurityContext securityContext;
    private InttraPrincipal principal;

    @BeforeEach
    void setUp() {
        rapidReservationService = mock(RapidReservationService.class);
        resource = new RapidReservationResource(rapidReservationService);
        securityContext = mock(SecurityContext.class);
        principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void createOrUpdateRapidReservation_success() {
        RapidReservation reservation = new RapidReservation();
        when(rapidReservationService.createOrUpdateRapidReservation(principal, reservation))
                .thenReturn(reservation);

        RapidReservation result = resource.createOrUpdateRapidReservation(securityContext, reservation);

        assertNotNull(result);
        verify(rapidReservationService).createOrUpdateRapidReservation(principal, reservation);
    }

    @Test
    void addRange_success() {
        Range range = new Range();
        RapidReservation reservation = new RapidReservation();
        when(rapidReservationService.addRange(principal, "companyId", "name", range))
                .thenReturn(reservation);

        RapidReservation result = resource.addRange(securityContext, "companyId", "name", range);

        assertNotNull(result);
        verify(rapidReservationService).addRange(principal, "companyId", "name", range);
    }

    @Test
    void getRapidReservation_success() {
        when(rapidReservationService.getRapidReservationForInttraCompanyId("companyId", "name"))
                .thenReturn(Collections.emptyList());

        List<RapidReservation> result = resource.getRapidReservation(securityContext, "companyId", "name");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(rapidReservationService).getRapidReservationForInttraCompanyId("companyId", "name");
    }

    @Test
    void deleteRapidReservationConfigurations_success() throws DBRecordNotFoundException {
        doNothing().when(rapidReservationService).deleteRapidReservation("companyId", "name");

        assertDoesNotThrow(() -> resource.deleteRapidReservationConfigurations(securityContext, "companyId", "name"));

        verify(rapidReservationService).deleteRapidReservation("companyId", "name");
    }

    @Test
    void deleteRapidReservationConfigurations_throwsDBRecordNotFoundException() throws DBRecordNotFoundException {
        doThrow(new DBRecordNotFoundException("Not found"))
                .when(rapidReservationService).deleteRapidReservation("companyId", "name");

        assertThrows(DBRecordNotFoundException.class, () ->
                resource.deleteRapidReservationConfigurations(securityContext, "companyId", "name"));

        verify(rapidReservationService).deleteRapidReservation("companyId", "name");
    }
}
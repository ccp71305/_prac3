package com.inttra.mercury.visibility.inbound.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationStatus;
import com.inttra.mercury.visibility.inbound.model.ContainerEventRollbackRequest;
import com.inttra.mercury.visibility.inbound.model.ProcessRequest;
import com.inttra.mercury.visibility.inbound.service.ContainerEventMigrationService;
import com.inttra.mercury.visibility.inbound.service.CustomerType;
import com.inttra.mercury.visibility.inbound.service.EmailService;
import com.inttra.mercury.visibility.inbound.service.OutboundThresholdService;
import com.inttra.mercury.visibility.inbound.service.ReprocessService;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SupportResourceTest {

    @Mock
    EmailService emailService;
    @Mock
    ReprocessService reprocessService;
    @Mock
    ContainerEventMigrationService containerEventMigrationService;
    @Mock
    OutboundThresholdService outboundThresholdService;
    @Mock
    SecurityContext securityContext;

    InttraPrincipal inttraPrincipal;

    SupportResource resource;

    @BeforeEach
    void setUp() {
        resource = new SupportResource(emailService, reprocessService, containerEventMigrationService, outboundThresholdService);
    }

    @Test
    void emailCarrierErrorReport() {
        LocalDateParam dateParam = Mockito.mock(LocalDateParam.class);
        doReturn(LocalDate.now()).when(dateParam).get();
        doReturn(new HashMap<>()).when(emailService).sendInboundErrorReportByEdiId(anyString(), any(LocalDate.class), any(LocalDate.class));
        assertNotNull(resource.emailCarrierErrorReport(securityContext, CustomerType.ediId, "CA20", dateParam, dateParam));
        verify(emailService).sendInboundErrorReportByEdiId(anyString(), any(LocalDate.class), any(LocalDate.class));

        doReturn(new HashMap<>()).when(emailService).sendInboundErrorReportByScacCode(anyString(), any(LocalDate.class), any(LocalDate.class));
        assertNotNull(resource.emailCarrierErrorReport(securityContext, CustomerType.scacCode, "CA2000", dateParam, dateParam));
        verify(emailService).sendInboundErrorReportByScacCode(anyString(), any(LocalDate.class), any(LocalDate.class));

        doReturn(new HashMap<>()).when(emailService).sendInboundErrorReportByInttraCompanyId(anyString(), any(LocalDate.class), any(LocalDate.class));
        assertNotNull(resource.emailCarrierErrorReport(securityContext, CustomerType.companyId, "802435", dateParam, dateParam));
        verify(emailService).sendInboundErrorReportByInttraCompanyId(anyString(), any(LocalDate.class), any(LocalDate.class));

        assertThrows(WebApplicationException.class, ()->resource.emailCarrierErrorReport(securityContext, null, "802435", null, null));
    }

    @Test
    void reprocessInboundContainerEvent() {
        doReturn(List.of("test")).when(reprocessService).reprocessInbound(eq("hashKey"));
        assertNotNull(resource.reprocessInboundContainerEvent(securityContext, "hashKey"));
        verify(reprocessService).reprocessInbound(eq("hashKey"));
    }

    @Test
    void reprocessOutboundContainerEvent() {
        doReturn(List.of("test")).when(reprocessService).reprocessOutbound(anyInt(), anyString());
        assertNotNull(resource.reprocessOutboundContainerEvent(securityContext, 1, "sortKey"));
        verify(reprocessService).reprocessOutbound(anyInt(), anyString());
    }

    @Test
    void reprocessPIOutboundContainerEvent() {
        doNothing().when(reprocessService).sendTPartnerIntegratorSqs(any(ProcessRequest.class));
        assertEquals(200, resource.reprocessPIOutboundContainerEvent(securityContext, new ProcessRequest()).getStatus());
        verify(reprocessService).sendTPartnerIntegratorSqs(any(ProcessRequest.class));
    }

    @Test
    void migrateCompany() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        doReturn("token").when(request).getHeader("Authorization");
        doReturn(ContainerEventMigrationStatus.builder().build()).when(containerEventMigrationService).migrateCustomerToNetworkServices(anyInt(), anyString());
        assertNotNull(resource.migrateCompany(request, 802435));
        verify(containerEventMigrationService).migrateCustomerToNetworkServices(anyInt(), anyString());
        verify(request).getHeader("Authorization");

        doThrow(new ValidationException("Validation Error")).when(containerEventMigrationService).migrateCustomerToNetworkServices(eq(802442), anyString());
        assertThrows(WebApplicationException.class, ()->resource.migrateCompany(request, 802442));
        verify(containerEventMigrationService).migrateCustomerToNetworkServices(eq(802442), anyString());
    }

    @Test
    void rollbackCompany() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        doReturn("token").when(request).getHeader("Authorization");
        doReturn(ContainerEventMigrationStatus.builder().build()).when(containerEventMigrationService).rollbackMigratedCustomerFromNetworkServices(any(ContainerEventRollbackRequest.class), anyString());
        assertNotNull(resource.rollbackCompany(request, new ContainerEventRollbackRequest()));
        verify(containerEventMigrationService).rollbackMigratedCustomerFromNetworkServices(any(ContainerEventRollbackRequest.class), anyString());
        verify(request).getHeader("Authorization");

        doThrow(new ValidationException("Validation Error")).when(containerEventMigrationService).rollbackMigratedCustomerFromNetworkServices(any(ContainerEventRollbackRequest.class), anyString());
        assertThrows(WebApplicationException.class, ()->resource.rollbackCompany(request, new ContainerEventRollbackRequest()));
    }

    @Test
    void getOutboundThreshold() {
        doReturn(List.of(OutboundThreshold.builder().build())).when(outboundThresholdService).getThresholds(anyInt());
        assertNotNull(resource.getOutboundThreshold(123));
        verify(outboundThresholdService).getThresholds(anyInt());
    }

    @Test
    void getAllOutboundThreshold() {
        doReturn(List.of(OutboundThreshold.builder().build())).when(outboundThresholdService).getThresholds(eq(null));
        assertNotNull(resource.getAllOutboundThreshold());
        verify(outboundThresholdService).getThresholds(eq(null));
    }

    @Test
    void updateOutboundThreshold() {
        assertThrows(WebApplicationException.class, ()->resource.updateOutboundThreshold(null, null));
        assertThrows(WebApplicationException.class, ()->resource.updateOutboundThreshold(123, null));
        OutboundThreshold threshold = OutboundThreshold.builder().build();
        threshold.setIntegrationProfileFormatId(456);
        assertThrows(WebApplicationException.class, ()->resource.updateOutboundThreshold(123, threshold));

        threshold.setIntegrationProfileFormatId(123);
        doReturn(threshold).when(outboundThresholdService).updateOutboundThreshold(any(OutboundThreshold.class));
        assertNotNull(resource.updateOutboundThreshold(123, threshold));
        verify(outboundThresholdService).updateOutboundThreshold(any(OutboundThreshold.class));

        doReturn(null).when(outboundThresholdService).updateOutboundThreshold(any(OutboundThreshold.class));
        assertThrows(WebApplicationException.class, ()->resource.updateOutboundThreshold(123, threshold));
    }
}
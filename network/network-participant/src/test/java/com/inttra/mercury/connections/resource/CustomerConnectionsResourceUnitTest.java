package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.service.CustomerConnectionService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerConnectionsResourceUnitTest {

    @Mock
    private CustomerConnectionService customerConnectionService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private CustomerConnectionsResource resource;

    @BeforeEach
    void setUp() {
        resource = new CustomerConnectionsResource(customerConnectionService);
    }

    @Test
    void testRegisterForPayments_success() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        
        PaymentRegistrationRequest request = PaymentRegistrationRequest.builder()
                .userId(123)
                .build();

        assertDoesNotThrow(() ->
                resource.registerForPayments(securityContext, request)
        );

        verify(customerConnectionService).registerForPayments(eq(principal), eq(request));
    }

    @Test
    void testRegisterForPayments_withDifferentUserIds() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        PaymentRegistrationRequest request1 = PaymentRegistrationRequest.builder()
                .userId(100)
                .build();
        PaymentRegistrationRequest request2 = PaymentRegistrationRequest.builder()
                .userId(200)
                .build();

        assertDoesNotThrow(() -> {
            resource.registerForPayments(securityContext, request1);
            resource.registerForPayments(securityContext, request2);
        });

        verify(customerConnectionService).registerForPayments(eq(principal), eq(request1));
        verify(customerConnectionService).registerForPayments(eq(principal), eq(request2));
    }

    @Test
    void testRegisterForPayments_extractsPrincipalFromSecurityContext() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        
        PaymentRegistrationRequest request = PaymentRegistrationRequest.builder()
                .userId(456)
                .build();

        assertDoesNotThrow(() ->
                resource.registerForPayments(securityContext, request)
        );

        verify(securityContext).getUserPrincipal();
        verify(customerConnectionService).registerForPayments(eq(principal), any());
    }

    @Test
    void testRegisterForPayments_serviceThrowsException() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        
        PaymentRegistrationRequest request = PaymentRegistrationRequest.builder()
                .userId(789)
                .build();
        
        doThrow(new RuntimeException("Registration failed"))
                .when(customerConnectionService).registerForPayments(any(), any());

        assertThrows(RuntimeException.class, () ->
                resource.registerForPayments(securityContext, request)
        );

        verify(customerConnectionService).registerForPayments(eq(principal), eq(request));
    }

    @Test
    void testRegisterForPayments_nullRequest() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // This would typically be caught by JAX-RS validation before reaching the method
        // But we test the behavior if it somehow got through
        assertDoesNotThrow(() ->
                resource.registerForPayments(securityContext, null)
        );

        verify(customerConnectionService).registerForPayments(eq(principal), isNull());
    }
}

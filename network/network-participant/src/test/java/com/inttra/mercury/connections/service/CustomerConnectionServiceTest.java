package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.connections.paymentproviders.paycargo.StubbedPaymentProvider;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class CustomerConnectionServiceTest {

    private SecurityContext securityContext;
    private NetworkParticipantService networkParticipantService;
    private PaymentProviderFactoryService paymentProviderFactoryService;
    private CustomerConnectionService customerConnectionService;
    private PaymentProvider paymentProvider;
    private ParticipantIdentifier participantIdentifier = ParticipantIdentifier.builder()
            .type(ParticipantIdentifierType.INTTRACompanyId).inttraCompanyId("10001").build();
    private int userId = 101;

    @Before
    public void setUp() throws Exception {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).networkParticipantId(119).roles(Collections.singleton("NETWORK_ADMIN")).build());
        networkParticipantService = mock(NetworkParticipantService.class);
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier))).thenReturn(Optional.of(NetworkParticipant.builder().id(119).inttraCompanyId(1000).build()));
        paymentProvider = mock(StubbedPaymentProvider.class);
        paymentProviderFactoryService = new PaymentProviderFactoryService(Collections.singleton(paymentProvider));
        customerConnectionService = new CustomerConnectionService(paymentProviderFactoryService, networkParticipantService);
    }

    @Test
    public void registerForPayments() {
        InttraPrincipal logggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        customerConnectionService.registerForPayments(logggedInUser, paymentRegistrationRequest);
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(paymentProvider, times(1)).registerForPayment(eq(paymentRegistrationRequest));
        verify(paymentProvider, times(2)).getProviderName();
        verifyNoMoreInteractions(networkParticipantService, paymentProvider);
    }
}
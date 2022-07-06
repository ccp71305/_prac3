package com.inttra.mercury.connections.paymentproviders;

import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.paycargo.StubbedPaymentProvider;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class PaymentProviderTest {

    private PaymentProvider paymentProvider;
    private NetworkParticipantService networkParticipantService;
    private UserService userService;
    private ParticipantIdentifier participantIdentifier = ParticipantIdentifier.builder()
            .type(ParticipantIdentifierType.INTTRACompanyId).inttraCompanyId("10001").build();
    private int userId = 101;

    @Before
    public void setUp() throws Exception {
        networkParticipantService = mock(NetworkParticipantService.class);
        userService = mock(UserService.class);
        paymentProvider = new StubbedPaymentProvider(networkParticipantService, userService);
    }

    @Test
    public void registerForPayment() {
        NetworkParticipant np = NetworkParticipant.builder().id(10001).build();
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier))).thenReturn(Optional.of(np));
        NetworkParticipantAttribute attribute = NetworkParticipantAttribute.builder().build();
        when(networkParticipantService.getParticipantAttributesByNetworkParticipantId(eq(10001))).thenReturn(Collections.emptyList());
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        paymentProvider.registerForPayment(paymentRegistrationRequest);
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(networkParticipantService, times(1)).getParticipantAttributesByNetworkParticipantId(eq(10001));
        verify(networkParticipantService, times(1)).addParticipantAttribute(any(NetworkParticipantAttribute.class));
        verifyNoMoreInteractions(networkParticipantService, userService);
    }

    @Test
    public void registerForPaymentAlreadyRegistered() {
        NetworkParticipant np = NetworkParticipant.builder().id(10001).build();
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier))).thenReturn(Optional.of(np));
        NetworkParticipantAttribute attribute = NetworkParticipantAttribute.builder()
                .name("REGISTERED_PAYMENT_PROVIDER")
                .value("TEST_PROVIDER")
                .active(true)
                .build();
        when(networkParticipantService.getParticipantAttributesByNetworkParticipantId(eq(10001))).thenReturn(Arrays.asList(attribute));
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        paymentProvider.registerForPayment(paymentRegistrationRequest);
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(networkParticipantService, times(1)).getParticipantAttributesByNetworkParticipantId(eq(10001));
        // Skip calling register and adding new attribute
        verifyNoMoreInteractions(networkParticipantService, userService);
    }

    @Test
    public void register() {
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        Assert.assertTrue(paymentProvider.register(paymentRegistrationRequest));
    }

    @Test
    public void getProviderName() {
        Assert.assertEquals("TEST_PROVIDER", paymentProvider.getProviderName());
    }
}
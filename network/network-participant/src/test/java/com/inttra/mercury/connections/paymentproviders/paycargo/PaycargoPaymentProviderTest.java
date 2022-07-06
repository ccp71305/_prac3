package com.inttra.mercury.connections.paymentproviders.paycargo;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.ExternalServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.paycargo.model.PaycargoUserSignUpResponse;
import com.inttra.mercury.connections.paymentproviders.paycargo.model.Result;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class PaycargoPaymentProviderTest {

    private PaycargoPaymentProvider paycargoPaymentProvider;
    private NetworkParticipantService networkParticipantService;
    private ServiceDefinition serviceDefinition;
    private GeographyService geographyService;
    private ExternalServiceClient externalServiceClient;
    private UserService userService;
    private ParticipantIdentifier participantIdentifier = ParticipantIdentifier.builder()
            .type(ParticipantIdentifierType.INTTRACompanyId).inttraCompanyId("10001").build();
    int userId = 101;

    private static final String TEST_NP_PATH = "connections/paymentproviders/testnetworkparticipant.json";
    private static final String TEST_USER_PATH = "connections/paymentproviders/testuser.json";

    @Before
    public void setUp() throws Exception {
        this.networkParticipantService = mock(NetworkParticipantService.class);
        serviceDefinition = new ServiceDefinition("Paycargo", "https://testurl.com");
        geographyService = mock(GeographyService.class);
        externalServiceClient = mock(ExternalServiceClient.class);
        userService = mock(UserService.class);
        paycargoPaymentProvider = new PaycargoPaymentProvider(networkParticipantService, serviceDefinition, geographyService, externalServiceClient, userService);

        NetworkParticipant np = ResourceHelper.getJsonResource(TEST_NP_PATH, NetworkParticipant.class);
        User user = ResourceHelper.getJsonResource(TEST_USER_PATH, User.class);
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier))).thenReturn(Optional.of(np));
        when(userService.getUserInternal(eq(userId))).thenReturn(user);
    }

    @Test
    public void register() {
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        PaycargoUserSignUpResponse userSignUpResponse = PaycargoUserSignUpResponse.builder()
                .result(Result.builder().code(200).msg("Created").build())
                .build();

        paycargoPaymentProvider.register(paymentRegistrationRequest);
        ArgumentCaptor<Entity> entityArgumentCaptor = ArgumentCaptor.forClass(Entity.class);

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                return Response.ok(userSignUpResponse).build();
            }
        }).when(externalServiceClient).post(anyString(), any(), any(), any(), eq(Response.class));

        verify(externalServiceClient).post(anyString(), entityArgumentCaptor.capture(), any(), any(), eq(Response.class));
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(userService, times(1)).getUserInternal(eq(userId));
        verifyNoMoreInteractions(networkParticipantService, userService, externalServiceClient);
    }

    @Test
    public void registerGenerateNoErrorOnFailure() {
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier)
                .userId(userId)
                .build();
        PaycargoUserSignUpResponse userSignUpResponse = PaycargoUserSignUpResponse.builder()
                .result(Result.builder().code(200).msg("Created").build())
                .build();

        paycargoPaymentProvider.register(paymentRegistrationRequest);
        ArgumentCaptor<Entity> entityArgumentCaptor = ArgumentCaptor.forClass(Entity.class);

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                return Response.serverError().build();
            }
        }).when(externalServiceClient).post(anyString(), any(), any(), any(), eq(Response.class));

        verify(externalServiceClient).post(anyString(), entityArgumentCaptor.capture(), any(), any(), eq(Response.class));
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(userService, times(1)).getUserInternal(eq(userId));
        verifyNoMoreInteractions(networkParticipantService, userService, externalServiceClient);
    }
}
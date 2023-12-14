package com.inttra.mercury.connections.paymentproviders.paycargo;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.ExternalServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.paycargo.model.PaycargoUserSignUpResponse;
import com.inttra.mercury.connections.paymentproviders.paycargo.model.Result;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Response;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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
    private ParticipantIdentifier participantIdentifier2 = ParticipantIdentifier.builder()
            .type(ParticipantIdentifierType.INTTRACompanyId).inttraCompanyId("10002").build();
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
        NetworkParticipant np2 = JsonSupport.deepCopy(np);
        np2.getAddress().stream().forEach(address -> {
            address.setCountry("INDIA");
        });
        User user = ResourceHelper.getJsonResource(TEST_USER_PATH, User.class);
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier))).thenReturn(Optional.of(np));
        when(networkParticipantService.getNetworkParticipant(eq(participantIdentifier2))).thenReturn(Optional.of(np2));
        when(userService.getUserInternal(eq(userId))).thenReturn(user);

        when(geographyService.getCountry(Country.builder().standardName("UNITED STATES").build()))
                .thenReturn(Country.builder().id(101).standardName("UNITED STATES").build());
        when(geographyService.getCountry(Country.builder().standardName("INDIA").build()))
                .thenReturn(Country.builder().id(102).standardName("INDIA").build());
        when(geographyService.getCurrencyCodeForCountry(eq(101), anyString())).thenReturn(Optional.of(CurrencyCode.builder().alphaCode("USD").build()));
        when(geographyService.getCurrencyCodeForCountry(eq(102), anyString())).thenReturn(Optional.of(CurrencyCode.builder().alphaCode("INR").build()));

        when(geographyService.getRegionForCountry(eq(101), anyString())).thenReturn(Optional.of(Region.builder().name("USA").build()));
        when(geographyService.getRegionForCountry(eq(102), anyString())).thenReturn(Optional.empty());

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
        Response response = mock(Response.class);
        when(response.readEntity(PaycargoUserSignUpResponse.class)).thenReturn(userSignUpResponse);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.getStatusInfo()).thenReturn(Response.Status.OK);
        when(externalServiceClient.post(anyString(), any(Entity.class), any(), any(), eq(Response.class))).thenReturn(response);

        paycargoPaymentProvider.register(paymentRegistrationRequest);
        verify(externalServiceClient).post(anyString(), any(Entity.class), any(), any(), eq(Response.class));
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier));
        verify(userService, times(1)).getUserInternal(eq(userId));
        verify(geographyService, times(1)).getCountry(any(Country.class));
        verify(geographyService, times(1)).getCurrencyCodeForCountry(anyInt(), anyString());
        verify(geographyService, times(1)).getRegionForCountry(anyInt(), anyString());
        verify(geographyService, times(1)).getSubdivision(any(Subdivision.class));
        verifyNoMoreInteractions(networkParticipantService, userService, externalServiceClient, geographyService);
    }

    @Test
    public void registrationSkipped() {
        PaymentRegistrationRequest paymentRegistrationRequest = PaymentRegistrationRequest.builder()
                .participantIdentifier(participantIdentifier2)
                .userId(userId)
                .build();
        paycargoPaymentProvider.register(paymentRegistrationRequest);
        verify(networkParticipantService, times(1)).getNetworkParticipant(eq(participantIdentifier2));
        verify(userService, times(1)).getUserInternal(eq(userId));
        verify(geographyService, times(1)).getCountry(any(Country.class));
        verify(geographyService, times(1)).getCurrencyCodeForCountry(anyInt(), anyString());
        verify(geographyService, times(1)).getRegionForCountry(anyInt(), anyString());
        verify(geographyService, times(1)).getSubdivision(any(Subdivision.class));
        // No invocation of ExternalClient
        verifyNoMoreInteractions(networkParticipantService, userService, externalServiceClient, geographyService);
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
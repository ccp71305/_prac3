package com.inttra.mercury.cam.contract.upload;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import java.io.InputStream;
import java.util.Optional;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

public class ContractImportFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setClientConfigurator(client -> client.register(MultiPartFeature.class))
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addProvider(MultiPartFeature.class)
            .addResource(injector.getInstance(ContractImportResource.class))
            .build();

    private CustomerService customerService = injector.getInstance(CustomerService.class);

    @Before
    public void setUp() throws Exception {
        super.setUp();
        NetworkParticipant maerskCarrier = new NetworkParticipant();
        maerskCarrier.setId(120);
        maerskCarrier.setName("Maersk Line");
        given(networkParticipantClientMock.findNetworkParticipantByScac("MAEU"))
                .willReturn(Optional.of(maerskCarrier));

        NetworkParticipant cmaCarrier = new NetworkParticipant();
        cmaCarrier.setId(125);
        cmaCarrier.setName("CMA Line");
        given(networkParticipantClientMock.findNetworkParticipantByScac("CMDU"))
                .willReturn(Optional.of(cmaCarrier));

        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(eq(GLOBAL_PARTICIPANT_ID), eq("carrier"), anyList()))
                .willReturn(ImmutableMap.of(120, true, 125, true));

        customerService.addCustomer(Customer.builder()
                .customerKey("customerHashKey")
                .alias("Nike Global")
                .address(Address.builder().build())
                .name("Nike Inc.")
                .build());
    }

    @Test
    public void shouldImportContracts() throws Exception {
        // given
        String fileName = "success_template.txt";
        InputStream fileStream = getClass().getResourceAsStream(fileName);
        final FormDataMultiPart multiPart = new FormDataMultiPart();
        multiPart.bodyPart(new FormDataBodyPart("file", fileStream, MediaType.APPLICATION_OCTET_STREAM_TYPE));
        String expectedResponse = readFile("success_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources
                .target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.entity(multiPart, MediaType.MULTIPART_FORM_DATA)));

        //then
        verify(networkParticipantClientMock).findNetworkParticipantByScac("MAEU");
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldFailInvalidImportData() throws Exception {
        // given
        String fileName = "fail_template.txt";
        InputStream fileStream = getClass().getResourceAsStream(fileName);
        final FormDataMultiPart multiPart = new FormDataMultiPart();
        multiPart.bodyPart(new FormDataBodyPart("file", fileStream, MediaType.APPLICATION_OCTET_STREAM_TYPE));
        String expectedResponse = readFile("fail_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources
                .target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.entity(multiPart, MediaType.MULTIPART_FORM_DATA)));

        //then
        verify(networkParticipantClientMock).findNetworkParticipantByScac("MAEU");
        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldFailImportAmbiguousData() throws Exception {
        // given
        String fileName = "ambiguous_data_template.txt";
        InputStream fileStream = getClass().getResourceAsStream(fileName);
        final FormDataMultiPart multiPart = new FormDataMultiPart();
        multiPart.bodyPart(new FormDataBodyPart("file", fileStream, MediaType.APPLICATION_OCTET_STREAM_TYPE));
        String expectedResponse = readFile("ambiguous_data_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources
                .target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.entity(multiPart, MediaType.MULTIPART_FORM_DATA)));

        //then
        verify(networkParticipantClientMock).findNetworkParticipantByScac("MAEU");
        verify(networkParticipantClientMock).findNetworkParticipantByScac("CMDU");
        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
    }
}

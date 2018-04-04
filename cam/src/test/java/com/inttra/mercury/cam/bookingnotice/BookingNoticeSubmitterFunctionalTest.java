package com.inttra.mercury.cam.bookingnotice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.AbstractModule;
import com.google.inject.Module;
import com.google.inject.Provides;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.core.SocketUtils;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class BookingNoticeSubmitterFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(BookingNoticeResource.class))
            .build();

    @Test
    public void shouldRespondWithSuccessForSingleRequest() throws Exception {
        execute("success_submit_single_booking_notice_request.json",
                "success_submit_single_booking_notice_response.json",
                200);
    }

    @Test
    public void shouldRespondWithErrorForSingleRequest() throws Exception {
        execute("error_submit_single_booking_notice_request.json",
                "error_submit_single_booking_notice_response.json",
                400);
    }

    @Test
    public void shouldRespondWithSuccessForBatchRequest() throws Exception {
        execute("success_submit_batch_booking_notice_request.json",
                "success_submit_single_booking_notice_response.json",
                200);
    }

    private void execute(String requestFileName, String responseFileName, int statusCode) throws Exception {
        // given
        String request = readFile(requestFileName, getClass());
        String expectedResponse = readFile(responseFileName, getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/booking-notices").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(statusCode);

        BookingNoticeResponse actual = fromJson(response.getBody(), new TypeReference<BookingNoticeResponse>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    private BookingNoticeResponse ignoreUniqueIds(BookingNoticeResponse response) {
        response.setTrackingId("$IGNORED$");
        return response;
    }

    @Override
    protected List<Module> getAdditionalModules() {
        List<Module> modules = new ArrayList<>(super.getAdditionalModules());
        modules.add(new AbstractModule() {
            @Override
            protected void configure() {
                bind(Executor.class).toInstance(Runnable::run);
            }

            @Provides
            public InttraPrincipal inttraPrincipal() {
                throw new RuntimeException("Using HTTP-request scoped bean is not allowed in asynchronous execution.");
            }
        });

        return modules;
    }
}

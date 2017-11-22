package com.inttra.mercury.cam.bookingnotice;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.bookingnotice.resources.ResponseHandler;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMatcher;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeValidator;
import com.inttra.mercury.cam.core.service.AuditService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

import static org.mockito.Mockito.mock;

public abstract class BookingNoticeTestFixture extends TestDataContext {

    private AuditService auditService = new AuditService(CLOCK);
    private BookingNoticeValidator bookingNoticeValidator = new BookingNoticeValidator(geographyClientMock, networkParticipantClientMock);
    private BookingNoticeSubmitterService bookingNoticeService = new BookingNoticeSubmitterService(bookingNoticeValidator, auditService,
            mock(BookingNoticeMatcher.class), bookingNoticeDao, Runnable::run);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new BookingNoticeResource(bookingNoticeService, new ResponseHandler()))
            .build();
}

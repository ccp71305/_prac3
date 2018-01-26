package com.inttra.mercury.cam.bookingnotice;

import com.google.inject.AbstractModule;
import com.google.inject.Module;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.guice.ElasticSearchStubModule;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.mock;

public abstract class BookingNoticeTestFixture extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(BookingNoticeResource.class))
            .build();

    @Override
    protected List<Module> getAdditionalModules() {
        return asList(new ElasticSearchStubModule(), new AbstractModule() {
            @Override
            protected void configure() {
                SupplyDao supplyDaoMock = mock(SupplyDao.class);
                ForecastDao forecastDaoMock = mock(ForecastDao.class);
                ContractDao contractDaoMock = mock(ContractDao.class);
                AllocationDao allocationDaoMock = mock(AllocationDao.class);
                BookingNoticeDao bookingNoticeDaoMock = mock(BookingNoticeDao.class);
                ForecastExternalDataValidator forecastDataValidatorMock = mock(ForecastExternalDataValidator.class);
                ForecastEnricher forecastEnricherMock = mock(ForecastEnricher.class);

                bind(SupplyDao.class).toInstance(supplyDaoMock);
                bind(ContractDao.class).toInstance(contractDaoMock);
                bind(ForecastDao.class).toInstance(forecastDaoMock);
                bind(AllocationDao.class).toInstance(allocationDaoMock);
                bind(BookingNoticeDao.class).toInstance(bookingNoticeDaoMock);
                bind(ForecastExternalDataValidator.class).toInstance(forecastDataValidatorMock);
                bind(ForecastEnricher.class).toInstance(forecastEnricherMock);
            }
        });
    }
}

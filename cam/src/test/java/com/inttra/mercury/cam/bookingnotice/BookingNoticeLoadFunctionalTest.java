package com.inttra.mercury.cam.bookingnotice;

import com.google.inject.Guice;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.Party;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeLoadResource;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMapper;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.redshift.MyBatisRedshiftModule;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import com.inttra.mercury.cam.redshift.model.BookingState;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import lombok.SneakyThrows;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.COMPANY_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.JAS_INTTRA_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.MAERSK_SCAC;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class BookingNoticeLoadFunctionalTest extends TestDataContext {

    private static final int KNOWN_PARENT_INTTRA_ID = JAS_INTTRA_ID;
    private static final String SQL_FOLDER = "redshift/sql/";
    private final ContainerAllocationConfig containerAllocationConfig = initContainerAllocationConfig();
    private TenantContext tenantContext = getTenantContext();
    private BookingNoticeSubmitterService bookingNoticeServiceMock = mock(BookingNoticeSubmitterService.class);
    private TenantContextFactory tenantContextFactory = injector.getInstance(TenantContextFactory.class);
    private ArgumentCaptor<List<BookingNotice>> bookingNoticeCaptor = ArgumentCaptor.forClass(List.class);
    private JdbcDataSource h2DataSource;
    private MyBatisRedshiftModule myBatisRedshiftModule = new MyBatisRedshiftModule(createH2DataSource());
    private BookingLoaderService bookingLoaderService = new BookingLoaderService(createBookingRepository(), new BookingNoticeMapper(injector.getInstance(NetworkParticipantServiceClient.class)), injector.getInstance(NetworkParticipantServiceClient.class), containerAllocationConfig);


    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new BookingNoticeLoadResource(tenantContextFactory, bookingNoticeServiceMock, bookingLoaderService))
            .build();

    private TenantContext getTenantContext() {
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(COMPANY_ID);
        return TenantContext.builder().principal(inttraPrincipal).build();
    }

    @Test
    public void shouldRetrieveAndSubmitBookingSuccessfully() throws Exception {
        //given
        prepareData(SQL_FOLDER + "data/normal_booking.sql");

        //when
        executeRequest(() -> resources.target("/booking-notices/load")
                .queryParam("processId", 1)
                .queryParam("processId", 2)
                .queryParam("processId", 3)
                .request().header("Authorization", "Bearer TOKEN")
                .get());

        //then
        verify(bookingNoticeServiceMock).submitBookingNoticesSync(eq(tenantContext), bookingNoticeCaptor.capture());

        List<BookingNotice> actualBookingNoticeList = bookingNoticeCaptor.getValue();

        assertThat(actualBookingNoticeList).hasSize(1);
        assertThat(actualBookingNoticeList.get(0).getReferences()).hasSize(2);
        assertThat(actualBookingNoticeList.get(0).getParties()).hasSize(1);
        assertThat(actualBookingNoticeList.get(0).getContainers()).hasSize(1);
        assertThat(actualBookingNoticeList.get(0).getBookerParticipantId()).isEqualTo(190);
    }

    @Test
    public void shouldMapBookingFieldsProperly() throws Exception {
        //given
        prepareData(SQL_FOLDER + "data/normal_booking.sql");

        //when
        executeRequest(() -> resources.target("/booking-notices/load")
                .queryParam("processId", 1)
                .request().header("Authorization", "Bearer TOKEN")
                .get());

        //then
        verify(bookingNoticeServiceMock).submitBookingNoticesSync(eq(tenantContext), bookingNoticeCaptor.capture());

        List<BookingNotice> actualBookingNoticeList = bookingNoticeCaptor.getValue();

        assertThat(actualBookingNoticeList).hasSize(1);
        BookingNotice bookingNotice = actualBookingNoticeList.get(0);

        assertThat(bookingNotice.getCarrier().getScac()).isEqualTo(MAERSK_SCAC);
        assertThat(bookingNotice.getState()).isEqualTo(BookingState.CONFIRM.getCode());

        assertThat(bookingNotice.getFirstMainCarriage()).isNotNull();
        assertThat(bookingNotice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC()).isEqualTo("2017-04-05T08:00:00");
        assertThat(bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc()).isEqualTo("SIKOP");
        assertThat(bookingNotice.getFirstMainCarriage().getVoyageNumber()).isEqualTo("714E");
        assertThat(bookingNotice.getFirstMainCarriage().getVesselName()).isEqualTo("GERDA MAERSK");
        assertThat(bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc()).isEqualTo("EGPSE");

        List<Reference> references = bookingNotice.getReferences();
        assertThat(references).hasSize(2).contains(
                new Reference("CarrierBookingNumber", "868501702"),
                new Reference("CarrierContractNumber", "7911980"));

        assertThat(bookingNotice.getParties())
                .hasSize(1)
                .contains(new Party("Consignor", "DHL LOGISTIKA DOO", null, 917958));

        assertThat(bookingNotice.getContainers())
                .hasSize(1)
                .contains(new Container("42G1", 1));
    }

    @Test
    public void shouldNotProcessBookingOfUnknownCompany() throws Exception {
        //given
        prepareData(SQL_FOLDER + "data/booking_of_unknown_company.sql");

        //when
        executeRequest(() -> resources.target("/booking-notices/load")
                .queryParam("processId", 1)
                .queryParam("processId", 2)
                .queryParam("processId", 3)
                .request().header("Authorization", "Bearer TOKEN")
                .get());

        //then
        verify(bookingNoticeServiceMock).submitBookingNoticesSync(eq(tenantContext), bookingNoticeCaptor.capture());

        List<BookingNotice> actualBookingNoticeList = bookingNoticeCaptor.getValue();

        assertThat(actualBookingNoticeList).isEmpty();
    }

    @Test
    public void shouldRetrieveBookingWithoutSubrecords() throws Exception {
        //given
        prepareData(SQL_FOLDER + "data/booking_without_relations.sql");

        //when
        executeRequest(() -> resources.target("/booking-notices/load")
                .queryParam("processId", 1)
                .queryParam("processId", 2)
                .queryParam("processId", 3)
                .request().header("Authorization", "Bearer TOKEN")
                .get());

        //then
        verify(bookingNoticeServiceMock).submitBookingNoticesSync(eq(tenantContext), bookingNoticeCaptor.capture());

        List<BookingNotice> actualBookingNoticeList = bookingNoticeCaptor.getValue();

        assertThat(actualBookingNoticeList).hasSize(1);
        assertThat(actualBookingNoticeList.get(0).getReferences()).isEmpty();
        assertThat(actualBookingNoticeList.get(0).getParties()).isEmpty();
        assertThat(actualBookingNoticeList.get(0).getContainers()).isEmpty();
    }

    private void prepareData(String sqlResourcePath) throws URISyntaxException, SQLException, FileNotFoundException {
        String absoluteScriptPath = new File(getClass().getResource(sqlResourcePath).toURI()).getAbsolutePath();
        new ScriptRunner(h2DataSource.getConnection()).runScript(new FileReader(absoluteScriptPath));
    }


    private BookingRepository createBookingRepository() {
        return Guice.createInjector(myBatisRedshiftModule).getInstance(BookingRepository.class);
    }

    @SneakyThrows
    private DataSource createH2DataSource() {
        String schemaName = "udl";
        String schemaScriptPath = new File(getClass().getResource(SQL_FOLDER + "init_schema.sql").toURI()).getAbsolutePath();
        String connectionUrlTemplate = "jdbc:h2:mem:test_db;MODE=PostgreSQL";

        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL(String.format(connectionUrlTemplate, schemaName));

        ScriptRunner sr = new ScriptRunner(dataSource.getConnection());
        sr.runScript(new FileReader(schemaScriptPath));
        this.h2DataSource = dataSource;
        return dataSource;
    }

    private ContainerAllocationConfig initContainerAllocationConfig() {
        ContainerAllocationConfig config = new ContainerAllocationConfig();
        config.setParentCompanyInttraIds(singletonList(KNOWN_PARENT_INTTRA_ID));
        return config;
    }

}

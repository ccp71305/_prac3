package com.inttra.mercury.cam.bookingnotice;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClientOptions;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.LockItem;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.google.inject.Guice;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.audit.MyBatisAuditModule;
import com.inttra.mercury.cam.audit.mapper.AuditRepository;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.config.BookingNoticePollerConfig;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import lombok.SneakyThrows;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.Before;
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
import java.util.concurrent.TimeUnit;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class BookingNoticePollerFunctionalTest extends TestDataContext {
    private static final String SQL_FOLDER = "audit/sql/";

    private static final Integer DEFAULT_LAST_AUDIT_PROCESS_ID = 2117481;
    private static final Integer LAST_AVAILABLE_AUDIT_PROCESS_ID = 2117482;

    private JdbcDataSource h2DataSource;

    private BookingLoaderService bookingLoaderService = mock(BookingLoaderService.class);

    private TenantContextFactory tenantContextFactory = new TenantContextFactory(null);

    private BookingNoticeSubmitterService bookingSubmitService = mock(BookingNoticeSubmitterService.class);

    private ArgumentCaptor<List<BookingNotice>> bookingNoticeListCaptor = ArgumentCaptor.forClass(List.class);
    private ArgumentCaptor<List<Integer>> auditProcessIdList = ArgumentCaptor.forClass(List.class);

    private LockClient lockClient = createLockClient();

    private MyBatisAuditModule myBatisAuditModule = new MyBatisAuditModule(createH2DataSource());

    private BookingNoticePollerConfig bookingNoticePollerConfig = createConfig();

    private BookingNoticePoller bookingNoticePoller = new BookingNoticePoller(lockClient, createAuditRepository(), bookingLoaderService, bookingSubmitService, bookingNoticePollerConfig, tenantContextFactory);

    @Before
    public void setUp() throws Exception {
        super.setUp();
        tenantContextFactory = injector.getInstance(TenantContextFactory.class);
        createLockTableIfNotExists();
    }

    @Test
    public void shouldSubmitPolledBookingRecordsAndUpdateLock() throws Exception {
        //given
        BookingNotice bookingNotice = new BookingNotice();
        given(bookingLoaderService.loadBookings(singletonList(LAST_AVAILABLE_AUDIT_PROCESS_ID))).willReturn(singletonList(bookingNotice));

        prepareData(SQL_FOLDER + "data/audit_with_booking_process.sql");

        //when
        bookingNoticePoller.loadNewBookingNotices();

        //then
        verify(bookingSubmitService).submitBookingNoticesSync(any(), bookingNoticeListCaptor.capture());
        assertThat(bookingNoticeListCaptor.getValue()).containsExactly(bookingNotice);

    }

    @Test
    public void shouldUpdateLockWithLatestProcessId() throws Exception {
        //given
        given(bookingLoaderService.loadBookings(any())).willReturn(singletonList(new BookingNotice()));

        prepareData(SQL_FOLDER + "data/audit_with_booking_process.sql");

        //when: poller runs multiple times
        bookingNoticePoller.loadNewBookingNotices();
        bookingNoticePoller.loadNewBookingNotices();

        //then
        Optional<LockItem> lockItem = lockClient.tryAcquireLock(BookingNoticePoller.LOCK_NAME);
        assertThat(lockItem).isPresent();
        Optional<String> lockData = lockItem.flatMap(item -> lockClient.getLockData(item));
        assertThat(lockData).isPresent().hasValue(LAST_AVAILABLE_AUDIT_PROCESS_ID.toString());
    }

    @Test
    public void shouldProcessRecordsInChunks() throws Exception {
        //given
        given(bookingLoaderService.loadBookings(any())).willReturn(singletonList(new BookingNotice()));

        prepareData(SQL_FOLDER + "data/audit_with_two_booking_processes.sql");

        //when
        bookingNoticePoller.loadNewBookingNotices();
        Optional<String> actualLockData1 = getLockData(BookingNoticePoller.LOCK_NAME);
        bookingNoticePoller.loadNewBookingNotices();
        Optional<String> actualLockData2 = getLockData(BookingNoticePoller.LOCK_NAME);

        //then
        verify(bookingLoaderService, times(2)).loadBookings(auditProcessIdList.capture());

        assertThat(auditProcessIdList.getAllValues()).containsExactly(singletonList(2117482), singletonList(2117483));
        assertThat(actualLockData1).hasValue("2117482");
        assertThat(actualLockData2).hasValue("2117483");
    }

    private Optional<String> getLockData(String lockName) {
        Optional<LockItem> lockItem = lockClient.tryAcquireLock(lockName);
        Optional<String> dataOptional = lockItem.flatMap(it -> lockClient.getLockData(it));
        lockItem.ifPresent(it -> lockClient.release(it));
        return dataOptional;
    }

    private AuditRepository createAuditRepository() {
        return Guice.createInjector(myBatisAuditModule).getInstance(AuditRepository.class);
    }

    private BookingNoticePollerConfig createConfig() {
        BookingNoticePollerConfig bookingNoticePollerConfig = new BookingNoticePollerConfig();
        bookingNoticePollerConfig.setDefaultLastAuditProcessId(DEFAULT_LAST_AUDIT_PROCESS_ID);
        bookingNoticePollerConfig.setAuditProcessQueryLimit(1);
        return bookingNoticePollerConfig;
    }

    private void prepareData(String sqlResourcePath) throws URISyntaxException, SQLException, FileNotFoundException {
        String absoluteScriptPath = new File(getClass().getResource(sqlResourcePath).toURI()).getAbsolutePath();
        new ScriptRunner(h2DataSource.getConnection()).runScript(new FileReader(absoluteScriptPath));
    }

    @SneakyThrows
    private DataSource createH2DataSource() {
        String schemaScriptPath = new File(getClass().getResource(SQL_FOLDER + "init_schema.sql").toURI()).getAbsolutePath();
        String connectionUrlTemplate = "jdbc:h2:mem:~/" + getClass().getSimpleName() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1";

        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL(connectionUrlTemplate);

        ScriptRunner sr = new ScriptRunner(dataSource.getConnection());
        sr.runScript(new FileReader(schemaScriptPath));
        this.h2DataSource = dataSource;
        return dataSource;
    }

    private void createLockTableIfNotExists() {
        CreateDynamoDBTableOptions lockTableOptions = CreateDynamoDBTableOptions.builder(dynamoDB.getAmazonDynamoDB(), new ProvisionedThroughput(2L, 2L), LockClient.LOCK_TABLE).build();
        try {
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(lockTableOptions);
        } catch (ResourceInUseException e) {
            //keep calm and carry on
        }
    }

    private LockClient createLockClient() {
        AmazonDynamoDB amazonDynamoDB = dynamoDB.getAmazonDynamoDB();
        CreateDynamoDBTableOptions lockTableOptions = CreateDynamoDBTableOptions
                .builder(amazonDynamoDB, new ProvisionedThroughput(8L, 1L), LockClient.LOCK_TABLE)
                .build();

        AmazonDynamoDBLockClient.createLockTableInDynamoDB(lockTableOptions);
        return new LockClient(new AmazonDynamoDBLockClient(
                AmazonDynamoDBLockClientOptions.builder(amazonDynamoDB, LockClient.LOCK_TABLE)
                        .withTimeUnit(TimeUnit.SECONDS)
                        .withLeaseDuration(5L)
                        .withHeartbeatPeriod(1L)
                        .withCreateHeartbeatBackgroundThread(true)
                        .build()));
    }
}
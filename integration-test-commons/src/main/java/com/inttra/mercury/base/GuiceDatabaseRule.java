package com.inttra.mercury.base;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.db.migration.ConnectionSettings;
import com.inttra.mercury.db.migration.DbMigrationRunner;
import com.inttra.mercury.db.migration.MigrationOptions;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.TestConfiguration;
import com.wix.mysql.EmbeddedMysql;
import com.wix.mysql.config.MysqldConfig;
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.jackson.Jackson;
import io.dropwizard.testing.ResourceHelpers;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.rules.ExternalResource;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.wix.mysql.EmbeddedMysql.anEmbeddedMysql;
import static com.wix.mysql.config.MysqldConfig.aMysqldConfig;
import static com.wix.mysql.distribution.Version.v5_7_latest;

public class GuiceDatabaseRule extends ExternalResource {
    private Injector injector;
    private final Collection<Class<?>> mappers;
    private final Collection<Module> modules;
    private final List<String> services;
    private static TestConfiguration testConfiguration;

    private static int PORT = 3306;
    private static String JDBC_URL = "";
    private static final String LOGIN = "admin";
    private static final String PASSWORD = "password";

    private EmbeddedMysql mysqld;

    private void startMySql() throws IOException {
        try {
            String resource = ResourceHelpers.resourceFilePath("config.yaml");
            ObjectMapper mapper = Jackson.newObjectMapper(new YAMLFactory());
            testConfiguration = mapper.readValue(new File(resource), TestConfiguration.class);
            System.out.println(testConfiguration.toString());
        } catch (Exception e) {
            System.out.println("Can't find local MySql config. Starting embedded MySql server...");
            startEmbeddedServer();
        }
    }

    private void startEmbeddedServer() throws IOException {
        try {
            if (testConfiguration == null || testConfiguration.isEmbedded()) {
                PORT = getRandomNumberInRange(49152, 65535);
                JDBC_URL = "jdbc:mysql://localhost:" + PORT + "/Network";

                MysqldConfig config = aMysqldConfig(v5_7_latest)
                        .withPort(PORT)
                        .withUser(LOGIN, PASSWORD)
                        .withTimeout(1, TimeUnit.MINUTES)
                        .build();

                mysqld = anEmbeddedMysql(config)
                        .addSchema("Network")
                        .start();
            }

            //No config file, go with default embedded.
            testConfiguration = new TestConfiguration();
            testConfiguration.setEmbedded(true);
            DataSourceFactory factory = new DataSourceFactory();
            testConfiguration.setDataSourceFactory(factory);
            factory.setDriverClass("com.mysql.jdbc.Driver");
            factory.setUrl(JDBC_URL);
            factory.setUser(LOGIN);
            factory.setPassword(PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            startEmbeddedServer();
        }
    }

    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules) {
        this(mappers, modules, ServiceName.ALL_SERVICES.toArray(new String[ServiceName.ALL_SERVICES.size()]));
    }

    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules, String... serviceNames) {
        this.mappers = mappers;
        this.modules = modules;
        services = Arrays.asList(serviceNames);
    }

    @Override
    protected void before() throws Throwable {
        startMySql();
        DbMigrationRunner migrationRunner = new DbMigrationRunner();
        ConnectionSettings connectionSettings = new ConnectionSettings(JDBC_URL, LOGIN, PASSWORD, false);
        migrationRunner.migrate(connectionSettings, new MigrationOptions("test", new HashSet<>(services)));

        DataSourceFactory dataSourceFactory = testConfiguration.getDataSourceFactory();

        final DataSource dataSource = dataSourceFactory.build(new MetricRegistry(), "test");
        Collection<Module> allModules = new ArrayList<Module>();
        allModules.addAll(modules);
        allModules.add(new MyBatisModule() {
            @Override
            protected void initialize() {
                environmentId("development");
                install(JdbcHelper.MySQL);

                bind(DataSource.class).toInstance(dataSource);
                bindTransactionFactoryType(JdbcTransactionFactory.class);

                addMapperClasses(mappers);
            }
        });
        injector = Guice.createInjector(allModules);
    }

    @Override
    protected void after() {
        mysqld.stop();
    }

    public <T> T getInstance(Class<T> type) {
        return injector.getInstance(type);
    }

    private static int getRandomNumberInRange(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        Random r = new Random();
        return r.nextInt((max - min) + 1) + min;
    }
}


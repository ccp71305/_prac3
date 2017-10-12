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
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.jackson.Jackson;
import io.dropwizard.testing.ResourceHelpers;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.rules.ExternalResource;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class GuiceDatabaseRule extends ExternalResource {
    private Injector injector;
    private final Collection<Class<?>> mappers;
    private final Collection<Module> modules;
    private final List<String> services;
    private static TestConfiguration testConfiguration;

    private final EmbeddedMySqlLauncher mySqlLauncher = new EmbeddedMySqlLauncher();
    private final DbMigrationRunner migrationRunner = new DbMigrationRunner();

    private void startMySql() {
        try {
            String resource = ResourceHelpers.resourceFilePath("config.sample.yaml");
            ObjectMapper mapper = Jackson.newObjectMapper(new YAMLFactory());
            testConfiguration = mapper.readValue(new File(resource), TestConfiguration.class);
            System.out.println(testConfiguration.toString());
        } catch (Exception e) {
            System.out.println("Can't find local MySql config. Starting embedded MySql server...");
            startEmbeddedServer();
        }
    }

    private void startEmbeddedServer() {
        mySqlLauncher.start();
        testConfiguration = new TestConfiguration();
        testConfiguration.setEmbedded(true);
        testConfiguration.setDataSourceFactory(mySqlLauncher.getDataSourceFactory());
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

        final DataSourceFactory dataSourceFactory = testConfiguration.getDataSourceFactory();

        String url = dataSourceFactory.getUrl();
        String user = dataSourceFactory.getUser();
        String password = dataSourceFactory.getPassword();
        ConnectionSettings connectionSettings = new ConnectionSettings(url, user, password, false);

        migrationRunner.migrate(connectionSettings, new MigrationOptions("test", new HashSet<>(services)));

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
        mySqlLauncher.close();
    }

    public <T> T getInstance(Class<T> type) {
        return injector.getInstance(type);
    }
}


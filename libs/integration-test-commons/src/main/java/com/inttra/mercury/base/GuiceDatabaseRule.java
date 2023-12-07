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
import com.inttra.mercury.dynamo.ServerSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.testing.TestConfiguration;
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.jackson.Jackson;
import io.dropwizard.util.Resources;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.rules.ExternalResource;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

public class GuiceDatabaseRule extends ExternalResource {
    private Injector injector;
    private final Collection<Class<?>> mappers;
    private final Collection<Module> modules;
    private final List<String> services;
    private static TestConfiguration testConfiguration;
    private boolean startDynamo = false;
    private List<Class> dynamoTables;

    private final EmbeddedMySqlLauncher mySqlLauncher = new EmbeddedMySqlLauncher();
    private final DbMigrationRunner migrationRunner = new DbMigrationRunner();
    private final ServerSupport serverSupport = new ServerSupport();

    private void startMySql() {
        try {
            String resource = resourceFilePath("config.yaml");
            ObjectMapper mapper = Jackson.newObjectMapper(new YAMLFactory());
            testConfiguration = mapper.readValue(new File(resource), TestConfiguration.class);
            System.out.println(testConfiguration.toString());
        } catch (Exception e) {
            System.out.println("Can't find local MySql config. Starting embedded MySql server...");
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

    public GuiceDatabaseRule(boolean startDynamo, List<Class> dynamoTables, Collection<Class<?>> mappers, Collection<Module> modules, String... serviceNames) {
        this.mappers = mappers;
        this.modules = modules;
        services = Arrays.asList(serviceNames);
        this.startDynamo = startDynamo;
        this.dynamoTables = dynamoTables;
    }

    @Override
    protected void before() throws Throwable {
        startMySql();

        final DataSourceFactory dataSourceFactory = testConfiguration.getDataSourceFactory();

        String url = dataSourceFactory.getUrl();
        String user = dataSourceFactory.getUser();
        String password = dataSourceFactory.getPassword();
        ConnectionSettings connectionSettings = new ConnectionSettings(url, user, password, false);

        migrationRunner.migrate(connectionSettings, new MigrationOptions("test", null, new LinkedHashSet<>(services)));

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

        if(startDynamo) {
            DynamoDbConfig dynamoDbConfig = DynamoDbConfig.builder()
                    .regionEndpoint(String.format("http://localhost:%d", serverSupport.getDynamoServerPort()))
                    .environment("development")
                    .signingRegion("us-west-2")
                    .build();

            startDynamo(dynamoDbConfig);
            allModules.add(new DynamoDBModule(dynamoDbConfig, null));
        }
        injector = Guice.createInjector(allModules);
    }

    private void startDynamo(DynamoDbConfig dynamoDbConfig) {
        try {
            serverSupport.start(dynamoTables, dynamoDbConfig);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startEmbeddedServer() {
        mySqlLauncher.start();
        testConfiguration = new TestConfiguration();
        testConfiguration.setEmbedded(true);
        testConfiguration.setDataSourceFactory(mySqlLauncher.getDataSourceFactory());
    }

    @Override
    protected void after() {
        mySqlLauncher.close();
        if (startDynamo) {
            try {
                serverSupport.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public <T> T getInstance(Class<T> type) {
        return injector.getInstance(type);
    }


    private String resourceFilePath(String resourceClassPathLocation) {
        try {
            return (new File(Resources.getResource(resourceClassPathLocation).toURI())).getAbsolutePath();
        } catch (RuntimeException var2) {
            throw var2;
        } catch (Exception var3) {
            throw new RuntimeException(var3);
        }
    }
}
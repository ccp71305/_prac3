package com.inttra.mercury.base;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.config.NetworkServicesConfiguration;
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
import java.util.ArrayList;
import java.util.Collection;

import static com.wix.mysql.EmbeddedMysql.anEmbeddedMysql;
import static com.wix.mysql.ScriptResolver.classPathScripts;
import static com.wix.mysql.config.MysqldConfig.aMysqldConfig;
import static com.wix.mysql.distribution.Version.v5_7_10;


public class GuiceDatabaseRule extends ExternalResource {
    private Injector injector;
    private final Collection<Class<?>> mappers;
    private final Collection<Module> modules;
    private static NetworkServicesConfiguration testConfiguration;

    static {
        try {
            String resource = ResourceHelpers.resourceFilePath("sample.yaml");
            ObjectMapper mapper = Jackson.newObjectMapper(new YAMLFactory());
            testConfiguration = mapper.readValue(new File(resource), NetworkServicesConfiguration.class);
            System.out.println(testConfiguration.toString());
        } catch (Exception e) {
            e.printStackTrace();
            //No config file, go with default embedded.
            testConfiguration = new NetworkServicesConfiguration();
            testConfiguration.setEmbedded(true);
            DataSourceFactory factory = new DataSourceFactory();
            testConfiguration.setDataSourceFactory(factory);
            factory.setDriverClass("com.mysql.cj.jdbc.Driver");
            factory.setUrl("jdbc:mysql://localhost:3306/Network");
            factory.setUser("admin");
            factory.setPassword("password");
        }

        if (testConfiguration == null || testConfiguration.isEmbedded()) {
            MysqldConfig config = aMysqldConfig(v5_7_10)
                    .withPort(3306)
                    .withUser("admin", "password")
                    .build();

            EmbeddedMysql mysqld = anEmbeddedMysql(config)
                    .addSchema("Network", classPathScripts("com/inttra/mercury/connectors/db/aurora/config/scripts/*.sql"))
                    .start();
        }
    }

    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules) {
        this.mappers = mappers;
        this.modules = modules;
    }

    @Override
    protected void before() throws Throwable {
        DataSourceFactory dataSourceFactory = testConfiguration.getDataSourceFactory();

        dataSourceFactory.setDriverClass(dataSourceFactory.getDriverClass());
        dataSourceFactory.setUrl(dataSourceFactory.getUrl());
        dataSourceFactory.setUser(dataSourceFactory.getUser());
        dataSourceFactory.setPassword(dataSourceFactory.getPassword());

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

    public <T> T getInstance(Class<T> type) {
        return injector.getInstance(type);
    }
}


package com.inttra.mercury.base;

import com.codahale.metrics.MetricRegistry;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.wix.mysql.EmbeddedMysql;
import com.wix.mysql.config.MysqldConfig;
import io.dropwizard.db.DataSourceFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.rules.ExternalResource;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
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

    static {
        MysqldConfig config = aMysqldConfig(v5_7_10)
              .withPort(3306)
              .withUser("admin", "password")
              .build();

        EmbeddedMysql mysqld = anEmbeddedMysql(config)
              .addSchema("Network", classPathScripts("com/inttra/mercury/connectors/db/aurora/config/scripts/*.sql"))
              .start();
    }

    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules) {
        this.mappers = mappers;
        this.modules = modules;
    }

    @Override
    protected void before() throws Throwable {
        DataSourceFactory dataSourceFactory = new DataSourceFactory();

        dataSourceFactory.setDriverClass("com.mysql.cj.jdbc.Driver");
        dataSourceFactory.setUrl("jdbc:mysql://localhost:3306/Network");
        dataSourceFactory.setUser("admin");
        dataSourceFactory.setPassword("password");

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


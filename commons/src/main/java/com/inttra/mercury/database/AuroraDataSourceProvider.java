package com.inttra.mercury.database;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.PooledDataSourceFactory;
import io.dropwizard.setup.Environment;

import javax.sql.DataSource;

@Singleton
public class AuroraDataSourceProvider implements Provider<DataSource> {
    private final DataSource dataSource;

    @Inject
    public AuroraDataSourceProvider(Environment environment, PooledDataSourceFactory configuration, String name) {
        dataSource = configuration.build(environment.metrics(), name);
    }

    public static AuroraDataSourceProvider getAuroraDataSourceProvider(Environment environment, ApplicationConfiguration configuration) {
        return new AuroraDataSourceProvider(environment, configuration.getDataSourceFactory(), "mysql");
    }


    @Override
    public DataSource get() {
        return dataSource;
    }
}

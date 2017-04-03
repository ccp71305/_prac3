package com.inttra.mercury;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

import javax.sql.DataSource;

@Singleton
public class NetworkDataSourceProvider implements Provider<DataSource> {
    private final DataSource dataSource;

    @Inject
    public NetworkDataSourceProvider(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    @Override
    public DataSource get() {
        return dataSource;
    }
}

package com.inttra.mercury.database;

import com.google.inject.PrivateModule;
import com.google.inject.Provider;
import com.google.inject.Scopes;
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.setup.Environment;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.util.Collection;

@Slf4j
@AllArgsConstructor
public class MyCustomBatisModule extends PrivateModule {

    private String name;
    private JdbcHelper jdbcHelper;
    private DataSourceFactory dataSourceFactory;
    private Environment environment;
    private Collection<Class<?>> mybatisMapperClasses;
    private Collection<Class<? extends Interceptor>> interceptors;

    private static final String ENVIRONMENT_ID_KEY = "EnvironementId";
    private static final String DEFAULT_ENVIRONMENTID = "development";

    /**
     * Creates bindings and other configurations private to this module. Use {@link #expose(Class)
     * expose()} to make the bindings in this module available externally.
     */
    @Override
    protected void configure() {
        install(new CustomBatisModule());
        if (mybatisMapperClasses != null && !mybatisMapperClasses.isEmpty()) {
            mybatisMapperClasses.forEach(aClass -> expose(aClass));
        }
    }

    private class CustomBatisModule extends MyBatisModule {

        @Override
        protected void initialize() {
            environmentId(getEnvironmentId());
            Provider<DataSource> dataSourceProvider = () -> dataSourceFactory.build(environment.metrics(), name);
            install(jdbcHelper);
            bind(DataSource.class).toProvider(dataSourceProvider).in(Scopes.SINGLETON);
            bindTransactionFactoryType(JdbcTransactionFactory.class);
            addMapperClasses(mybatisMapperClasses);
            if (interceptors != null && !interceptors.isEmpty()) {
                addInterceptorsClasses(interceptors);
            }
        }

        private String getEnvironmentId() {
            if(dataSourceFactory != null && dataSourceFactory.getProperties() != null) {
                return dataSourceFactory.getProperties().getOrDefault(ENVIRONMENT_ID_KEY, DEFAULT_ENVIRONMENTID);
            }
            return DEFAULT_ENVIRONMENTID;
        }
    }
}

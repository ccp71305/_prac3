package com.inttra.mercury.database;

import com.google.inject.Provider;
import com.google.inject.Scopes;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.util.Collection;

public class MyBatisConfigModule extends org.mybatis.guice.MyBatisModule {
    Collection<Class<?>> mybatisMapperClasses;
    Provider dataSourceProvider;

    public MyBatisConfigModule(Collection<Class<?>> myBatisMapperClasses, Provider dataSourceProvider) {
        this.mybatisMapperClasses = myBatisMapperClasses;
        this.dataSourceProvider = dataSourceProvider;
    }

    @Override
    protected void initialize() {
        environmentId("development");
        install(JdbcHelper.MySQL);
        bind(DataSource.class).toProvider(dataSourceProvider).in(Scopes.SINGLETON);
        bindTransactionFactoryType(JdbcTransactionFactory.class);
        addMapperClasses(mybatisMapperClasses);
    }

}

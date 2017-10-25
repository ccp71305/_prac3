package com.inttra.mercury.cam.redshift;

import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.guice.MyBatisModule;

import javax.sql.DataSource;

import static java.util.Collections.singletonList;

public class MyBatisRedshiftModule extends MyBatisModule {

    private static final String ENVIRONMENT_ID = "development";

    private final DataSource dataSource;

    public MyBatisRedshiftModule(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    protected void initialize() {
        environmentId(ENVIRONMENT_ID);
        bindTransactionFactoryType(JdbcTransactionFactory.class);
        bindDataSourceProvider(() -> dataSource);
        addMapperClasses(singletonList(BookingRepository.class));
    }
}

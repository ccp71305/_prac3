package com.inttra.mercury.connectors.db.aurora.client;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.NetworkParticipantServiceConfiguration;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

/**
 * Aurora DB Client & Connection Management
 */
@Singleton
public class AuroraDBClient implements IAuroraDBClient {

    private static String resource = "com/inttra/mercury/connectors/db/aurora/config/mybatis-config.xml";

    private static SqlSessionFactory sqlSessionFactory = null;

    private static String environment = null;

    @Inject
    public AuroraDBClient(NetworkParticipantServiceConfiguration networkParticipantServiceConfiguration) {
        environment = networkParticipantServiceConfiguration.getApplicationConfiguration().getEnvironment();
    }

    @Override
    public SqlSessionFactory getSqlSessionFactory() {
        if (sqlSessionFactory == null) {
            try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
                sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream, environment);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return sqlSessionFactory;
    }
}

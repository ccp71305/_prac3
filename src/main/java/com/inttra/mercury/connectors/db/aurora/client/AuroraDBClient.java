package com.inttra.mercury.connectors.db.aurora.client;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import java.io.IOException;
import java.io.InputStream;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

/**
 * Aurora DB Client & Connection Management
 */
public class AuroraDBClient {

    private static String DB_URL = "jdbc:mysql://network.cwn04vp6nhxu.us-east-1.rds.amazonaws.com/Network";
    private static String DB_USER = "admin";
    private static String DB_PASS = "password";
    private static String resource = "com/inttra/mercury/connectors/db/aurora/config/mybatis-config.xml";

    private static SqlSessionFactory sqlSessionFactory = null;

    static {
        //TODO: need to clean up and change to constructor
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IntegrationProfile integrationProfile = session.selectOne("com.inttra.mercury.model.networkparticipant.IntegrationProfileMapper.SelectIntegrationProfile", "9705c61e-6152-46f0-9904-f2d05d1ad867");
            System.out.println(integrationProfile.getId());
            System.out.println(integrationProfile.getCreatedBy());
        }
    }

    public SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }
}

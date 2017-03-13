package com.inttra.mercury.connectors.db.aurora.client;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

/**
 * Aurora DB Client & Connection Management
 */
public class AuroraDBClient implements IAuroraDBClient {

    private static String resource = "com/inttra/mercury/connectors/db/aurora/config/mybatis-config.xml";

    private static SqlSessionFactory sqlSessionFactory = null;

    public AuroraDBClient() {
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream, "development");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            NetworkParticipant networkParticipant = session.selectOne("com.inttra.mercury.model.networkparticipant.NetworkParticipantMapper.SelectNetworkParticipant", "9705c61e-6152-46f0-9904-f2d05d1ad867");
            System.out.println(networkParticipant.getId());
            System.out.println(networkParticipant.getAddress());
        }
    }

    @Override
    public SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }
}

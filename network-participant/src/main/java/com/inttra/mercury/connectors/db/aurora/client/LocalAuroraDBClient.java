package com.inttra.mercury.connectors.db.aurora.client;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.wix.mysql.EmbeddedMysql;
import com.wix.mysql.config.MysqldConfig;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

import static com.wix.mysql.EmbeddedMysql.anEmbeddedMysql;
import static com.wix.mysql.ScriptResolver.classPathScripts;
import static com.wix.mysql.config.MysqldConfig.aMysqldConfig;
import static com.wix.mysql.distribution.Version.v5_7_10;

/**
 * Aurora DB Client & Connection Management
 */
public class LocalAuroraDBClient implements IAuroraDBClient {

    private static String resource = "com/inttra/mercury/connectors/db/aurora/config/mybatis-config.xml";

    private static SqlSessionFactory sqlSessionFactory = null;

    static {
        MysqldConfig config = aMysqldConfig(v5_7_10)
              .withPort(3306)
              .withUser("admin", "password")
              .build();


        EmbeddedMysql mysqld = anEmbeddedMysql(config)
              .addSchema("Network", classPathScripts("com/inttra/mercury/connectors/db/aurora/config/scripts/*.sql"))
              .start();
    }

    public LocalAuroraDBClient() {
        // Shutdown Hook provides - explicit mysqld.stop() not needed.

        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream, "local");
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

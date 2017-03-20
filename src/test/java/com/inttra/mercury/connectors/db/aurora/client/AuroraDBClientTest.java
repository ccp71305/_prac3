package com.inttra.mercury.connectors.db.aurora.client;

import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * AuroraDBClientTest
 */
public class AuroraDBClientTest {

    @Test
    public void getSqlSessionFactory() {
        AuroraDBClient auroraDBClient = new AuroraDBClient();
        SqlSessionFactory sqlSessionFactory = auroraDBClient.getSqlSessionFactory();
        SqlSession sqlSession = sqlSessionFactory.openSession();
        sqlSession.close();
        assertTrue(true);
    }

}
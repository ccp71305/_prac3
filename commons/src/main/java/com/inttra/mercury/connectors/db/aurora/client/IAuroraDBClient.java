package com.inttra.mercury.connectors.db.aurora.client;

import org.apache.ibatis.session.SqlSessionFactory;

/**
 * Aurora DB Client Interface
 */
@Deprecated
public interface IAuroraDBClient {
    SqlSessionFactory getSqlSessionFactory();
}

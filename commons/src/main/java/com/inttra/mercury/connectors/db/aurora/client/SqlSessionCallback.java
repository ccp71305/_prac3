package com.inttra.mercury.connectors.db.aurora.client;

import org.apache.ibatis.session.SqlSession;

/**
 * Callback for SqlSession
 */

@FunctionalInterface
public interface SqlSessionCallback<T> {

    public T handle(SqlSession session);

}

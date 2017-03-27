package com.inttra.mercury.message.model;


import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.util.HashMap;
import java.util.Map;

public class FormatQueryBuilder implements IMyBatisQueryBuilder<Format> {

    // <select id="SeletFormatById" from FormatMapper.xml (MyBatis Configuration)
    private static String SELECT_FORMAT_BY_ID_QUERY = "com.inttra.mercury.connectors.db.aurora.config.mapper.FormatMapper.SelectFormatById";

    /**
     * {@inheritDoc}
     */
    @Override
    public String getSelectByPrimaryKeyQuery() {
        return SELECT_FORMAT_BY_ID_QUERY;
    }

    @Override
    public String getPrimaryKey(Format format) {
        return String.valueOf(format.getId());
    }

    @Override
    public String getInsertQuery() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getUpdateQuery() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getDeleteQuery() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, Object> getObjectMap(Format format) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", format.getId());
        return objectMap;
    }


}

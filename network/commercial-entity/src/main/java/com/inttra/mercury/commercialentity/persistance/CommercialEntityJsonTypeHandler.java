package com.inttra.mercury.commercialentity.persistance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MyBatis TypeHandler that serialises/deserialises CommercialEntity to/from a JSON string column.
 */
@MappedTypes(CommercialEntity.class)
public class CommercialEntityJsonTypeHandler extends BaseTypeHandler<CommercialEntity> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, CommercialEntity parameter, JdbcType jdbcType)
            throws SQLException {
        try {
            ps.setString(i, MAPPER.writeValueAsString(parameter));
        } catch (Exception e) {
            throw new SQLException("Error serialising CommercialEntity to JSON", e);
        }
    }

    @Override
    public CommercialEntity getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return deserialise(rs.getString(columnName));
    }

    @Override
    public CommercialEntity getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return deserialise(rs.getString(columnIndex));
    }

    @Override
    public CommercialEntity getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return deserialise(cs.getString(columnIndex));
    }

    private CommercialEntity deserialise(String json) throws SQLException {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, CommercialEntity.class);
        } catch (Exception e) {
            throw new SQLException("Error deserialising CommercialEntity from JSON", e);
        }
    }
}






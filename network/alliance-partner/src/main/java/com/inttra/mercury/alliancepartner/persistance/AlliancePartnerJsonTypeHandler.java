package com.inttra.mercury.alliancepartner.persistance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(AlliancePartner.class)
public class AlliancePartnerJsonTypeHandler extends BaseTypeHandler<AlliancePartner> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, AlliancePartner parameter, JdbcType jdbcType)
            throws SQLException {
        try {
            ps.setString(i, MAPPER.writeValueAsString(parameter));
        } catch (Exception e) {
            throw new SQLException("Error serialising AlliancePartner to JSON", e);
        }
    }

    @Override
    public AlliancePartner getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return deserialize(rs.getString(columnName));
    }

    @Override
    public AlliancePartner getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return deserialize(rs.getString(columnIndex));
    }

    @Override
    public AlliancePartner getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return deserialize(cs.getString(columnIndex));
    }

    private AlliancePartner deserialize(String json) throws SQLException {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, AlliancePartner.class);
        } catch (Exception e) {
            throw new SQLException("Error deserialising AlliancePartner from JSON", e);
        }
    }
}

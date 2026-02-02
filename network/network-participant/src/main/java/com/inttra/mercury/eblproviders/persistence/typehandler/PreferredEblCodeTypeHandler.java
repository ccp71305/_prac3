package com.inttra.mercury.eblproviders.persistence.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.CallableStatement;
import com.inttra.mercury.eblproviders.model.PreferredEblCodeType;

public class PreferredEblCodeTypeHandler extends BaseTypeHandler<PreferredEblCodeType> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, PreferredEblCodeType parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }

    @Override
    public PreferredEblCodeType getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return value == null ? null : PreferredEblCodeType.valueOf(value);
    }

    @Override
    public PreferredEblCodeType getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return value == null ? null : PreferredEblCodeType.valueOf(value);
    }

    @Override
    public PreferredEblCodeType getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return value == null ? null : PreferredEblCodeType.valueOf(value);
    }
}

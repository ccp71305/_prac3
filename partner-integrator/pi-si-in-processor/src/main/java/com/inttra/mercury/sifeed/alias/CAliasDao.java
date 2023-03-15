package com.inttra.mercury.sifeed.alias;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class CAliasDao {
    private final DBI jdbi;

    @Inject
    public CAliasDao(DBI jdbi) {
        this.jdbi = jdbi;
    }


    public int getEntityIdByAlias(String alias, List<NAliasType> aliasTypes,
                                  int ownerEntityId, NEntityType entityType) throws EPersistence,
            EAliasNoDataFound {
        int entityId = 0;
        Handle handle = jdbi.open();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet resultRow = null;

        try {
            conn = handle.getConnection();
            stmt = conn.prepareStatement(" SELECT ENTITY_ID FROM inttra.ALIAS_ENTITY AE, inttra.ALIAS A WHERE " +
                    " AE.alias_entity_id = A.alias_entity_id " +
                    " AND upper(A.ALIAS) = ? " +
                    " AND AE.ALIAS_TYPE_ID in (?) " +
                    " AND AE.OWNER_ENTITY_ID= ? " +
                    " AND AE.OWNER_ENTITY_TYPE_ID= ? " +
                    " AND A.DELETED= ? ");

            List<String> aliasTypeCodes = aliasTypes.stream().map(a->String.valueOf(a.getCode())).collect(Collectors.toList());
            stmt.setString(1, alias != null ? alias.toUpperCase() : alias);
            stmt.setString(2, String.join(",", aliasTypeCodes));
            stmt.setInt(3, ownerEntityId);
            stmt.setInt(4, entityType.getCode());
            stmt.setInt(5, 0);

            resultRow = stmt.executeQuery();

            if (resultRow != null && resultRow.next()) {
                entityId = resultRow.getInt("ENTITY_ID");
            } else {
                throw new EAliasNoDataFound("Entity Id not found. alias:"
                        + alias + ", aliasType:" + aliasTypeCodes
                        + ", ownerEntityId:" + ownerEntityId + ", entityType:"
                        + entityType);
            }
            return entityId;
        } catch (EAliasNoDataFound ex) {
            throw ex;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (resultRow != null)
                try {
                    resultRow.close();
                } catch (SQLException e) {
                }

            if (stmt != null)
                try {
                    stmt.close();
                } catch (SQLException e) {
                }

            if (conn != null)
                try {
                    conn.close();
                } catch (SQLException e) {
                }

            if (handle != null)
                try {
                    handle.close();
                } catch (Exception e) {
                }
        }
    }

}

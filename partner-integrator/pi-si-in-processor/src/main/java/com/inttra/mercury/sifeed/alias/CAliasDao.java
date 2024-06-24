package com.inttra.mercury.sifeed.alias;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class CAliasDao {
    private final Jdbi jdbi;

    @Inject
    public CAliasDao(Jdbi jdbi) {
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
            List<String> aliasCodes = aliasTypes.stream().map(a -> String.valueOf(a.getCode())).collect(Collectors.toList());
            String joinedAliasCodes = String.join(",", aliasCodes);
            stmt = conn.prepareStatement(" SELECT ENTITY_ID FROM inttra.ALIAS_ENTITY AE, inttra.ALIAS A WHERE " +
                    " AE.alias_entity_id = A.alias_entity_id " +
                    " AND upper(A.ALIAS) = ? " +
                    " AND AE.ALIAS_TYPE_ID in ("+ joinedAliasCodes +") " +
                    " AND AE.OWNER_ENTITY_ID= ? " +
                    " AND AE.OWNER_ENTITY_TYPE_ID= ? " +
                    " AND A.DELETED= ? ");

            stmt.setString(1, alias != null ? alias.toUpperCase() : alias);
            stmt.setInt(2, ownerEntityId);
            stmt.setInt(3, entityType.getCode());
            stmt.setInt(4, 0);

            resultRow = stmt.executeQuery();

            if (resultRow != null && resultRow.next()) {
                entityId = resultRow.getInt("ENTITY_ID");
            } else {
                throw new EAliasNoDataFound("Entity Id not found. alias:"
                        + alias + ", aliasType:" + aliasTypes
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

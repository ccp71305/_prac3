package com.inttra.mercury.message.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.message.model.Format;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.StatementContext;

import java.sql.ResultSet;
import java.sql.SQLException;

public class FormatDao {

    private DBI dbi;

    @Inject
    public FormatDao(DBI dbi) {
        this.dbi = dbi;
    }

    private final String selectById = "select id, format, description from messageformat where id = ?";
    public Format getFormatById(final int id) {
        return dbi.withHandle(h ->
            h.createQuery(selectById)
                    .bind(0, id)
                    .map(this::map)
                    .first()
        );
    }

    Format map(int index, ResultSet r, StatementContext ctx) throws SQLException {
        Format f = Format.builder()
                .id(r.getInt("id"))
                .format(r.getString("format"))
                .description(r.getString("description"))
                .build();
        return f;
    }



}

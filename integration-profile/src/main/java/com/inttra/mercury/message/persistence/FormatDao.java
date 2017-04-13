package com.inttra.mercury.message.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.message.model.Format;
import lombok.extern.java.Log;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.StatementContext;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Log
public class FormatDao {

    private DBI dbi;

    @Inject
    public FormatDao(DBI dbi) {
        this.dbi = dbi;
    }

    private final String selectById = "select id, code, format, directionCode, envelopeCode, contextCode, " +
          "description, inttraVersion, envelopeVersion, grouped, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy from Format where id = ?";

    private final String selectAll = "select id, code, format, directionCode, envelopeCode, contextCode, " +
          "description, inttraVersion, envelopeVersion, grouped, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy from Format";

    public Format getFormatById(final int id) {
        return dbi.withHandle(h ->
            h.createQuery(selectById)
                    .bind(0, id)
                    .map(this::map)
                    .first()
        );
    }

    public List<Format> getFormat() {
        return dbi.withHandle(h ->
              h.createQuery(selectAll)
                    .map(this::map)
                    .list()
        );
    }

    Format map(int index, ResultSet r, StatementContext ctx) throws SQLException {
        Format f = Format.builder()
              .id(r.getInt("id"))
              .code(r.getString("code"))
              .format(r.getString("format"))
              .directionCode(r.getString("directionCode"))
              .envelopeCode(r.getString("envelopeCode"))
              .contextCode(r.getString("contextCode"))
              .description(r.getString("description"))
              .inttraVersion(r.getString("inttraVersion"))
              .envelopeVersion(r.getString("envelopeVersion"))
              .grouped(r.getBoolean("grouped"))
              .active(r.getBoolean("active"))
              .createdDateUtc(r.getDate("createdDate"))
              .createdBy(r.getString("createdBy"))
              .lastModifiedDateUtc(r.getDate("lastModifiedDate"))
              .lastModifiedBy(r.getString("lastModifiedBy"))
              .build();
        return f;
    }

}

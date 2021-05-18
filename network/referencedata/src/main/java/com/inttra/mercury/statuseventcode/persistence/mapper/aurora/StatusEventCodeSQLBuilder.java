package com.inttra.mercury.statuseventcode.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import org.apache.ibatis.jdbc.SQL;

public class StatusEventCodeSQLBuilder {
    public String buildStatusEventCodeSearchQuery(StatusEventCode statusEventCode) {

        return new SQL() {{
            SELECT("`eventCode`, `description`, `classifier`, `active` " +
                    "`createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`")
                    .FROM("StatusEventCode s");

            if (!Strings.isNullOrEmpty(statusEventCode.getEventCode())) {
                WHERE("s.eventCode = #{eventCode}");
            }

            if (!Strings.isNullOrEmpty(statusEventCode.getClassifier())) {
                WHERE("s.classifier = #{classifier}");
            }

            if (!Strings.isNullOrEmpty(statusEventCode.getDescription())) {
                WHERE("s.description like '%' + lower(#{description}) + '%'");
            }
            WHERE("s.active = #{active}");
        }}.toString();
    }
}

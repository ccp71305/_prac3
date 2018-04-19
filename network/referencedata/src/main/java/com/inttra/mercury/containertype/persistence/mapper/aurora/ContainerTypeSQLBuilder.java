package com.inttra.mercury.containertype.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.containertype.model.ContainerType;
import org.apache.ibatis.jdbc.SQL;

public class ContainerTypeSQLBuilder {

    public static final int TEU = 20;

    public String buildContainerTypeSearchQuery(ContainerType containerType) {

        return new SQL(){{
            SELECT("`Id`, `typeCode`, `groupCode`, `typeCategory`, `description`, `shortDescription`, `oogFlag`, `listHeight`, `height`, " +
                    "`listLength`, `length`, `listWidth`, `width`, `spareIndicator`, `nonStandardType`, `displayFlag`, `displayCategory`, `statusCode`, " +
                    "`lastModifiedDate`, `lastModifiedBy`, `length` / " + TEU + " as `teu`" ).FROM ("ContainerType ct");

            if (!Strings.isNullOrEmpty(containerType.getTypeCode())) {
                WHERE("ct.typeCode = #{typeCode}");
            }

            if (!Strings.isNullOrEmpty(containerType.getGroupCode())) {
                WHERE("ct.groupCode = #{groupCode}");
            }

            if (!Strings.isNullOrEmpty(containerType.getTypeCategory())) {
                WHERE("ct.typeCategory = #{typeCategory}");
            }

            if (!Strings.isNullOrEmpty(containerType.getDescription())) {
                WHERE("ct.description = #{description}");
            }

            if (containerType.isDisplayFlag()) {
                WHERE("ct.displayFlag = #{displayFlag}");
            }

            WHERE("ct.statusCode = #{statusCode}");
        }}.toString();
    }
}
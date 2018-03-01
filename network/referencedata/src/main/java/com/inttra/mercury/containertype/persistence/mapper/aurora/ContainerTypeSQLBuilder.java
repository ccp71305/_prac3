package com.inttra.mercury.containertype.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.packagetype.model.PackageType;
import org.apache.ibatis.jdbc.SQL;

public class ContainerTypeSQLBuilder {

    public String buildContainerTypeSearchQuery(ContainerType containerType) {

        return new SQL(){{
            SELECT("`Id`, `typeCode`, `groupCode`, `typeCategory`, `description`, `shortDescription`, `oogFlag`, `listHeight`, `height`, " +
                    "`listLength`, `length`, `listWidth`, `width`, `spareIndicator`, `nonStandardType`, `displayFlag`, `displayCategory`, `statusCode`, " +
                    "`lastModifiedDate`, `lastModifiedBy`" ).FROM ("Network.ContainerType ct");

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

            if (containerType.getStatusCode() != null) {
                WHERE("ct.statusCode = #{statusCode}");
            }

        }}.toString();
    }
}
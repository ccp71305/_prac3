package com.inttra.mercury.packagetype.persistence.mapper.aurora;

import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.PackageType;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface PackageTypeMapper {

    @Select("SELECT `Id`, `standardName`, `shortName`, `description`, `edifactCode`, `x12Code`, `xmlCode`, `statusCode`, " +
            "`lastModifiedDate`, `lastModifiedBy` FROM `Network`.`PackageType`")
    @Results(id="PackageTypeResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "shortName", property = "shortName"),
            @Result(column = "description", property = "description"),
            @Result(column = "edifactCode", property = "edifactCode"),
            @Result(column = "x12Code", property = "x12Code"),
            @Result(column = "xmlCode", property = "xmlCode"),
            @Result(column = "StatusCode", property = "StatusCode"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<PackageType> selectAll();

    @SelectProvider(type = PackageTypeSQLBuilder.class, method = "buildPackageTypeSearchQuery")
    @ResultMap("PackageTypeResult")
    List<PackageType> selectPackageTypes(PackageType packageType);
}

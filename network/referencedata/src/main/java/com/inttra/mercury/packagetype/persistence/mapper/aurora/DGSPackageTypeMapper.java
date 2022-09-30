package com.inttra.mercury.packagetype.persistence.mapper.aurora;

import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface DGSPackageTypeMapper {

    @Select("SELECT `Id`, `standardName`, `shortName`, `description`, `imoCode`, `edifactCode`, `x12Code`, `type`, " +
            "`xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy` FROM `DGSPackageType` WHERE type='inner'")
    @Results(id="DGSInnerPackageTypeResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "shortName", property = "shortName"),
            @Result(column = "description", property = "description"),
            @Result(column = "imoCode", property = "imoCode"),
            @Result(column = "type", property = "type"),
            @Result(column = "edifactCode", property = "edifactCode"),
            @Result(column = "x12Code", property = "x12Code"),
            @Result(column = "xmlCode", property = "xmlCode"),
            @Result(column = "statusCode", property = "statusCode"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<DGSPackageType> selectAllInnerPackageTypes();

    @Select("SELECT `Id`, `standardName`, `shortName`, `description`, `imoCode`, `edifactCode`, `x12Code`, `type`, " +
            "`xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy` FROM `DGSPackageType` WHERE type='outer'")
    @Results(id="DGSOuterPackageTypeResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "shortName", property = "shortName"),
            @Result(column = "description", property = "description"),
            @Result(column = "imoCode", property = "imoCode"),
            @Result(column = "type", property = "type"),
            @Result(column = "edifactCode", property = "edifactCode"),
            @Result(column = "x12Code", property = "x12Code"),
            @Result(column = "xmlCode", property = "xmlCode"),
            @Result(column = "statusCode", property = "statusCode"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<DGSPackageType> selectAllOuterPackageTypes();

    @SelectProvider(type = PackageTypeSQLBuilder.class, method = "buildDGSPackageTypeSearchQuery")
    @Results(id="DGSPackageTypeResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "shortName", property = "shortName"),
            @Result(column = "description", property = "description"),
            @Result(column = "imoCode", property = "imoCode"),
            @Result(column = "type", property = "type"),
            @Result(column = "edifactCode", property = "edifactCode"),
            @Result(column = "x12Code", property = "x12Code"),
            @Result(column = "xmlCode", property = "xmlCode"),
            @Result(column = "statusCode", property = "statusCode"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<DGSPackageType> selectDGSPackageTypes(PackageType packageType);
}

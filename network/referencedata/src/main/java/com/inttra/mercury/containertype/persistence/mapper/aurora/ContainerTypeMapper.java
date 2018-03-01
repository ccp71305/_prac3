package com.inttra.mercury.containertype.persistence.mapper.aurora;

import com.inttra.mercury.containertype.model.ContainerType;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ContainerTypeMapper {

    @Select("SELECT `Id`, `typeCode`, `groupCode`, `typeCategory`, `description`, `shortDescription`, `oogFlag`, `listHeight`, `height`, " +
            "`listLength`, `length`, `listWidth`, `width`, `spareIndicator`, `nonStandardType`, `displayFlag`, `displayCategory`, `statusCode`, " +
            "`lastModifiedDate`, `lastModifiedBy` FROM `Network`.`ContainerType`")
    @Results(id="containerTypeResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "typeCode", property = "typeCode"),
            @Result(column = "groupCode", property = "groupCode"),
            @Result(column = "typeCategory", property = "typeCategory"),
            @Result(column = "description", property = "description"),
            @Result(column = "shortDescription", property = "shortDescription"),
            @Result(column = "oogFlag", property = "oogFlag"),
            @Result(column = "listHeight", property = "listHeight"),
            @Result(column = "height", property = "height"),
            @Result(column = "listLength", property = "listLength"),
            @Result(column = "length", property = "length"),
            @Result(column = "listWidth", property = "listWidth"),
            @Result(column = "width", property = "width"),
            @Result(column = "spareIndicator", property = "spareIndicator"),
            @Result(column = "nonStandardType", property = "nonStandardType"),
            @Result(column = "displayFlag", property = "displayFlag"),
            @Result(column = "displayCategory", property = "displayCategory"),
            @Result(column = "statusCode", property = "statusCode"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<ContainerType> selectAll();

    @SelectProvider(type = ContainerTypeSQLBuilder.class, method = "buildContainerTypeSearchQuery")
    @ResultMap("containerTypeResult")
    List<ContainerType> selectContainerTypes(ContainerType containerType);

}

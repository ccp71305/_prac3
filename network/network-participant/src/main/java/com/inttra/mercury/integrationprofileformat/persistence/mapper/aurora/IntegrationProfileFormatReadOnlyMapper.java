package com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileFormatReadOnlyMapper {

    @Select("SELECT Id, integrationProfileId, formatId, transformerName, active, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfileFormat WHERE Id = #{id}")
    @Results(id="IntegrationProfileFormatResult", value = {
          @Result(property = "integrationProfileFormatId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "formatId", column = "formatId"),
          @Result(property = "archiveFormatType", column = "formatId", one =@One(select="getArchiveFormatType")),
          @Result(property = "transformer", column = "transformerName"),
          @Result(property = "integrationProfileFormatAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileFormatAttributes")),
          @Result(property = "active", column = "active"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    IntegrationProfileFormat selectById(int id);

    @Select("SELECT Id, integrationProfileId, formatId, transformerName, active, " +
            "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM IntegrationProfileFormat")
    @ResultMap("IntegrationProfileFormatResult")
    List<IntegrationProfileFormat> selectAll();

    @SelectProvider(type = IntegrationProfileFormatSQLBuilder.class, method = "buildIntegrationProfileFormatSearchQuery")
    @ResultMap("IntegrationProfileFormatResult")
    List<IntegrationProfileFormat> select(IntegrationProfileFormat integrationProfileFormat);

    @Select("SELECT archiveFormatType FROM Network.Format where Id = #{id}")
    String getArchiveFormatType();

    @Select("SELECT Id, integrationProfileFormatId, integrationProfileFormatAttrTypeCode, value, " +
            "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM IntegrationProfileFormatAttribute WHERE integrationProfileFormatId = #{id}")
    @Results(value = {
            @Result(property = "integrationProfileFormatAttributeId", column = "Id", id = true),
            @Result(property = "integrationProfileFormatId", column = "integrationProfileFormatId"),
            @Result(property = "code", column = "integrationProfileFormatAttrTypeCode"),
            @Result(property = "value", column = "value"),
            @Result(property = "createdBy", column = "createdBy"),
            @Result(property = "createdDateUtc", column = "createdDate"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
            @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfileFormatAttribute> getIntegrationProfileFormatAttributes(int id);
}

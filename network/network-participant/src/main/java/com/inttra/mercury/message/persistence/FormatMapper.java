package com.inttra.mercury.message.persistence;

import com.inttra.mercury.message.model.Format;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FormatMapper {

    @Select("select id, code, format, directionCode, envelopeCode, contextCode, " +
            "description, inttraVersion, envelopeVersion, grouped, active, createdDate, " +
            "createdBy, lastModifiedDate, lastModifiedBy from Format where id = #{id}")
    @Results(id="Format", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "code", column = "code"),
            @Result(property = "format", column = "format"),
            @Result(property = "directionCode", column = "directionCode"),
            @Result(property = "envelopeCode", column = "envelopeCode"),
            @Result(property = "contextCode", column = "contextCode"),
            @Result(property = "description", column = "description"),
            @Result(property = "inttraVersion", column = "inttraVersion"),
            @Result(property = "envelopeVersion", column = "envelopeVersion"),
            @Result(property = "grouped", column = "grouped"),
            @Result(property = "createdDateUtc", column = "createdDate"),
            @Result(property = "createdBy", column = "createdBy"),
            @Result(property = "lastModifiedDateUtc", column = "lastModifiedDate"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy"),    })
    Format selectById(int id);

    @Select("select id, code, format, directionCode, envelopeCode, contextCode, " +
            "description, inttraVersion, envelopeVersion, grouped, active, createdDate, " +
            "createdBy, lastModifiedDate, lastModifiedBy from Format")
    @ResultMap("Format")
    List<Format> selectAll();

    @Select("select id, code, format, directionCode, envelopeCode, contextCode, " +
            "description, inttraVersion, envelopeVersion, grouped, active, createdDate, " +
            "createdBy, lastModifiedDate, lastModifiedBy from Format where directionCode = 'outbound' ")
    @ResultMap("Format")
    List<Format> selectAllOutbound();

    @Select("select id, code, format, directionCode, envelopeCode, contextCode, " +
            "description, inttraVersion, envelopeVersion, grouped, active, createdDate, " +
            "createdBy, lastModifiedDate, lastModifiedBy from Format where directionCode = 'inbound' ")
    @ResultMap("Format")
    List<Format> selectAllInbound();
}

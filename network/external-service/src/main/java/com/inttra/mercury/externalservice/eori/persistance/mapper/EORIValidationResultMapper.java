package com.inttra.mercury.externalservice.eori.persistance.mapper;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EORIValidationResultMapper {

    @Insert("INSERT INTO EoriNumber (eoriNumber, valid, errorMessage, expirationDate, lastModifiedDate) " +
            "VALUES (#{eoriNumber}, #{valid}, #{errorMessage}, #{expirationDate}, NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "valid = VALUES(valid), " +
            "errorMessage = VALUES(errorMessage), " +
            "expirationDate = VALUES(expirationDate), " +
            "lastModifiedDate = NOW()")
    void upsert(EORIDetails entity);

    @Select({
        "<script>",
        "SELECT eoriNumber, valid, errorMessage, expirationDate, lastModifiedDate FROM EoriNumber ",
        "WHERE eoriNumber IN ",
        "<foreach item='item' index='index' collection='list' open='(' separator=',' close=')'>",
        "#{item}",
        "</foreach>",
        "AND expirationDate > NOW()",
        "</script>"
    })
    List<EORIDetails> findByEoriNumbers(@Param("list") List<String> eoriNumbers);

}

package com.inttra.mercury.externalservice.eori.persistance.mapper;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Set;

@Mapper
public interface EORIValidationResultMapper {

    @Insert("insert into Network.EoriNumber (eoriNumber, valid, message, expirationDate, createdDate) " +
            "values (#{eoriNumber}, #{valid}, #{message}, #{expirationDate}, now()) " +
            "on duplicate key update " +
            "valid = values(valid), " +
            "message = values(message), " +
            "expirationDate = values(expirationDate), " +
            "createdDate = now()")
    void upsert(EORIDetails entity);

    @Select({
        "<script>",
        "select eoriNumber, valid, message, expirationDate, createdDate from Network.EoriNumber ",
        "where binary eoriNumber in ",
        "<foreach item='item' index='index' collection='set' open='(' separator=',' close=')'>",
        "#{item}",
        "</foreach>",
        "and expirationDate > now()",
        "</script>"
    })
    Set<EORIDetails> findByEoriNumbers(@Param("set") Set<String> eoriNumbers);

}

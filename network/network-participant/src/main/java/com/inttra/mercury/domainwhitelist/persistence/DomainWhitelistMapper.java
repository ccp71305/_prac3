package com.inttra.mercury.domainwhitelist.persistence;

import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public interface DomainWhitelistMapper {

    @Insert({"INSERT INTO CompanyDomainWhitelist",
            "(id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy) ",
            "VALUES (null, #{inttraCompanyId}, #{domain}, #{lastModifiedDate}, #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertDomainWhitelist(CompanyDomainWhitelist companyDomainWhitelist);

    @Select("SELECT id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy " +
            " FROM Network.CompanyDomainWhitelist where inttraCompanyId = #{inttraCompanyId, jdbcType=NUMERIC}")
    @Results(id = "companyDomainWhitelistResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "domain", property = "domain"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<CompanyDomainWhitelist> getDomainsByInttraCompanyId(@Param("inttraCompanyId") int inttraCompanyId);

    @Delete("DELETE FROM Network.CompanyDomainWhitelist WHERE id=#{id, jdbcType=NUMERIC}")
    void deleteDomainById(@Param("id") int id);

    @Select("SELECT id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy " +
            " FROM Network.CompanyDomainWhitelist where id = #{id, jdbcType=NUMERIC}")
    @Results(id = "companyDomainWhitelistIdResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "domain", property = "domain"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    CompanyDomainWhitelist getDomainById(@Param("id") int id);
    @Select("SELECT id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy " +
            " FROM Network.CompanyDomainWhitelist where lower(domain) = #{domain, jdbcType=VARCHAR}")
    @Results(id = "companyDomainWhitelistbyDomainResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "domain", property = "domain"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<CompanyDomainWhitelist> getDomainsByDomainName(@Param("domain") String domain);
}

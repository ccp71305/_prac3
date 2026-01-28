
package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.EBLProvider;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.ResultMap;

import java.util.List;
import java.util.Optional;

/**
 * MyBatis mapper interface for EBLProvider CRUD operations.
 * Provides database access methods for managing eBL providers.
 */
public interface EBLProviderMapper {

    /**
     * Result mapping for EBLProvider
     */
    @Results(id = "EBLProviderResult", value = {
        @Result(property = "id", column = "id"),
        @Result(property = "name", column = "name"),
        @Result(property = "code", column = "code"),
        @Result(property = "dcsaCode", column = "dcsaCode"),
        @Result(property = "active", column = "active"),
        @Result(property = "created", column = "created"),
        @Result(property = "createdBy", column = "createdBy"),
        @Result(property = "lastModified", column = "lastModified"),
        @Result(property = "updatedBy", column = "updatedBy")
    })
    @Select("SELECT id, name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy FROM Network.EBLProvider WHERE id = #{id}")
    Optional<EBLProvider> findById(@Param("id") Long id);

    /**
     * Find an eBL provider by its name and code.
     */
    @Select("SELECT id, name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy FROM Network.EBLProvider WHERE name = #{name} AND code = #{code}")
    @ResultMap("EBLProviderResult")
    Optional<EBLProvider> findByNameAndCode(@Param("name") String name, @Param("code") String code);

    /**
     * Find an eBL provider by its name and DCSA code.
     */
    @Select("SELECT id, name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy FROM Network.EBLProvider WHERE name = #{name} AND dcsaCode = #{dcsaCode}")
    @ResultMap("EBLProviderResult")
    Optional<EBLProvider> findByNameAndDCSACode(@Param("name") String name, @Param("dcsaCode") String dcsaCode);

    /**
     * Insert a new eBL provider
     */
        @Insert("INSERT INTO Network.EBLProvider (name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy) " +
            "VALUES (#{name}, #{code}, #{dcsaCode}, #{active}, CURRENT_TIMESTAMP, #{createdBy}, CURRENT_TIMESTAMP, #{updatedBy})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(EBLProvider provider);

    /**
     * Update an existing eBL provider
     */
        @Update("UPDATE Network.EBLProvider SET " +
            "name = #{name}, " +
            "code = #{code}, " +
            "dcsaCode = #{dcsaCode}, " +
            "active = #{active}, " +
            "lastModified = CURRENT_TIMESTAMP, " +
            "updatedBy = #{updatedBy} " +
            "WHERE id = #{id}")
        int update(EBLProvider provider);

    /**
     * Delete an eBL provider by ID
     */
    @Delete("DELETE FROM Network.EBLProvider WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * Find all active eBL providers
     */
    @Select("SELECT id, name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy FROM Network.EBLProvider WHERE active = 1 ORDER BY name")
    @ResultMap("EBLProviderResult")
    List<EBLProvider> findAllActive();

    /**
     * Find all eBL providers (active and inactive)
     */
    @Select("SELECT id, name, code, dcsaCode, active, created, createdBy, lastModified, updatedBy FROM Network.EBLProvider ORDER BY name")
    @ResultMap("EBLProviderResult")
    List<EBLProvider> findAll();

    /**
     * Activate an eBL provider (soft activation)
     */
    @Update("UPDATE Network.EBLProvider SET active = 1, lastModified = CURRENT_TIMESTAMP, updatedBy = #{updatedBy} WHERE id = #{id}")
    int activate(@Param("id") Long id, @Param("updatedBy") String updatedBy);

    /**
     * Deactivate an eBL provider (soft deletion)
     */
    @Update("UPDATE Network.EBLProvider SET active = 0, lastModified = CURRENT_TIMESTAMP, updatedBy = #{updatedBy} WHERE id = #{id}")
    int deactivate(@Param("id") Long id, @Param("updatedBy") String updatedBy);

    /**
     * Check if eBL provider exists and is active
     */
    @Select("SELECT CASE WHEN EXISTS (SELECT 1 FROM Network.EBLProvider WHERE id = #{id} AND active = 1) THEN 1 ELSE 0 END")
    boolean existsAndActive(@Param("id") Long id);

}

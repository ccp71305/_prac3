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

import java.util.List;
import java.util.Optional;

/**
 * MyBatis mapper interface for EBLProvider CRUD operations.
 * Provides database access methods for managing eBL providers.
 */
public interface EBLProviderMapper {

        /*
         * ==========================================
         * Column / table constants to avoid duplication
         * (Interfaces fields are implicitly public static final)
         * ==========================================
         */
        String TABLE = "Network.EBLProvider";
        String CARRIER_EBL_PROVIDER_TABLE = "Network.carrier_ebl_provider";
        String BASE_COLUMNS = "id, name, code, active, created, lastModified";

        /**
         * Result mapping for EBLProvider
         */
        @Results(id = "EBLProviderResult", value = {
                        @Result(property = "id", column = "id"),
                        @Result(property = "name", column = "name"),
                        @Result(property = "code", column = "code"),
                        @Result(property = "active", column = "active"),
                        @Result(property = "created", column = "created"),
                        @Result(property = "lastModified", column = "lastModified")
        })
        @Select("SELECT " + BASE_COLUMNS + " FROM " + TABLE + " WHERE id = #{id}")
        Optional<EBLProvider> findById(@Param("id") Long id);

        /**
         * Find an eBL provider by its name and code.
         * Returns an Optional which will be empty if no matching provider is found.
         */
        @Select("SELECT " + BASE_COLUMNS + " FROM " + TABLE + " WHERE name = #{name} AND code = #{code}")
        @org.apache.ibatis.annotations.ResultMap("EBLProviderResult")
        Optional<EBLProvider> findByNameAndCode(@Param("name") String name, @Param("code") String code);

        /**
         * Insert a new eBL provider
         */
        @Insert("INSERT INTO " + TABLE + " (name, code, active, created, lastModified) " +
                        "VALUES (#{name}, #{code}, #{active}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(EBLProvider provider);

        /**
         * Update an existing eBL provider
         */
        @Update("UPDATE " + TABLE + " SET " +
                        "name = #{name}, " +
                        "code = #{code}, " +
                        "active = #{active}, " +
                        "lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int update(EBLProvider provider);

        /**
         * Delete an eBL provider by ID
         */
        @Delete("DELETE FROM " + TABLE + " WHERE id = #{id}")
        int deleteById(@Param("id") Long id);

        /**
         * Find all active eBL providers
         */
        @Select("SELECT " + BASE_COLUMNS + " FROM " + TABLE + " WHERE active = 1 ORDER BY name")
        @org.apache.ibatis.annotations.ResultMap("EBLProviderResult")
        List<EBLProvider> findAllActive();

        /**
         * Find all eBL providers (active and inactive)
         */
        @Select("SELECT " + BASE_COLUMNS + " FROM " + TABLE + " ORDER BY name")
        @org.apache.ibatis.annotations.ResultMap("EBLProviderResult")
        List<EBLProvider> findAll();

        /**
         * Activate an eBL provider (soft activation)
         */
        @Update("UPDATE " + TABLE + " SET active = 1, lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int activate(@Param("id") Long id);

        /**
         * Deactivate an eBL provider (soft deletion)
         */
        @Update("UPDATE " + TABLE + " SET active = 0, lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int deactivate(@Param("id") Long id);

        /**
         * Check if eBL provider exists and is active
         */
        // Using EXISTS avoids counting all rows and can be more efficient
        @Select("SELECT CASE WHEN EXISTS (SELECT 1 FROM " + TABLE
                        + " WHERE id = #{id} AND active = 1) THEN 1 ELSE 0 END")
        boolean existsAndActive(@Param("id") Long id);

        @Select("SELECT p.* FROM " + TABLE
                        + " p JOIN " + CARRIER_EBL_PROVIDER_TABLE
                        + " c ON p.id = c.ebl_provider_id WHERE c.carrier_network_participant_id = #{carrierNetworkParticipantId} AND p.active = 1 and c.active = 1")
        @org.apache.ibatis.annotations.ResultMap("EBLProviderResult")
        List<EBLProvider> findCarrierConnectedEBLProviders(
                        @Param("carrierNetworkParticipantId") Long carrierNetworkParticipantId);

}

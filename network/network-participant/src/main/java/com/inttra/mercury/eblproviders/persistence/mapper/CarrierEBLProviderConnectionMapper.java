package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.Optional;

/**
 * MyBatis mapper interface for CarrierEblProviderConnection CRUD operations.
 * Provides database access methods for managing carrier-eBL provider
 * relationships.
 */
public interface CarrierEBLProviderConnectionMapper {

        /**
         * Result mapping for CarrierEblProviderConnection
         */
        @Results(id = "CarrierEblProviderConnectionResult", value = {
                        @Result(property = "id", column = "id"),
                        @Result(property = "carrierNetworkParticipantId", column = "carrierNetworkParticipantId"),
                        @Result(property = "eblProviderId", column = "eblProviderId"),
                        @Result(property = "preferredEBLProviderCodeId", column = "preferredEBLProviderCodeId"),
                        @Result(property = "active", column = "active"),
                        @Result(property = "created", column = "created"),
                        @Result(property = "lastModified", column = "lastModified")
        })
        @Select("SELECT id, carrierNetworkParticipantId, eblProviderId, preferredEBLProviderCodeId, active, created, lastModified " +
                        "FROM Carrier_EBLProvider_Connection WHERE id = #{id}")
        Optional<CarrierEblProviderConnection> findById(@Param("id") Long id);

        /**
         * Find a carrier-eBL provider connection by carrier and provider IDs
         *
         * @param carrierNetworkParticipantId carrier network participant id
         * @param eblProviderId               ebl provider id
         * @return Optional containing the connection if found
         */
        @ResultMap("CarrierEblProviderConnectionResult")
        @Select("SELECT id, carrierNetworkParticipantId, eblProviderId, preferredEBLProviderCodeId, active, created, lastModified " +
                        "FROM Carrier_EBLProvider_Connection WHERE carrierNetworkParticipantId = #{carrierNetworkParticipantId} "
                        +
                        "AND eblProviderId = #{eblProviderId} LIMIT 1")
        Optional<CarrierEblProviderConnection> findByCarrierAndProvider(
                        @Param("carrierNetworkParticipantId") Long carrierNetworkParticipantId,
                        @Param("eblProviderId") Long eblProviderId);

        /**
         * Insert a new carrier-eBL provider connection
         */
        @Insert("INSERT INTO Carrier_EBLProvider_Connection " +
                        "(carrierNetworkParticipantId, eblProviderId, preferredEBLProviderCodeId, active, created, lastModified) " +
                        "VALUES (#{carrierNetworkParticipantId}, #{eblProviderId}, #{preferredEBLProviderCodeId}, #{active}, " +
                        "CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(CarrierEblProviderConnection connection);

        /**
         * Update an existing carrier-eBL provider connection
         */
        @Update("UPDATE Carrier_EBLProvider_Connection SET " +
                        "carrierNetworkParticipantId = #{carrierNetworkParticipantId}, " +
                        "eblProviderId = #{eblProviderId}, " +
                        "preferredEBLProviderCodeId = #{preferredEBLProviderCodeId}, " +
                        "active = #{active}, " +
                        "lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int update(CarrierEblProviderConnection connection);

        /**
         * Delete a carrier-eBL provider connection by ID
         */
        @Delete("DELETE FROM Carrier_EBLProvider_Connection WHERE id = #{id}")
        int deleteById(@Param("id") Long id);

        /**
         * Activate a connection (soft activation)
         */
        @Update("UPDATE Carrier_EBLProvider_Connection SET active = 1, lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int activate(@Param("id") Long id);

        /**
         * Deactivate a connection (soft deletion)
         */
        @Update("UPDATE Carrier_EBLProvider_Connection SET active = 0, lastModified = CURRENT_TIMESTAMP " +
                        "WHERE id = #{id}")
        int deactivate(@Param("id") Long id);

        /**
         * Find preferred EBL provider code by ID (for validation)
         * @param preferredEBLProviderCodeId the code ID
         * @return the code ID if found, null otherwise
         */
        @Select("SELECT id FROM EBLProviderCodeType WHERE id = #{preferredEBLProviderCodeId} LIMIT 1")
        Long findPreferredCodeById(@Param("preferredEBLProviderCodeId") Long preferredEBLProviderCodeId);

        /**
         * Update only the preferredEBLProviderCodeId for a given connection.
         * @param connectionId the connection ID
         * @param preferredCodeId the new preferred EBL Provider Code ID
         * @return the number of affected rows
         */
        @Update("UPDATE Carrier_EBLProvider_Connection SET preferredEBLProviderCodeId = #{preferredCodeId}, lastModified = CURRENT_TIMESTAMP WHERE id = #{connectionId}")
        int updatePreferredEBLProviderCodeId(@Param("connectionId") Long connectionId, @Param("preferredCodeId") Long preferredCodeId);
}

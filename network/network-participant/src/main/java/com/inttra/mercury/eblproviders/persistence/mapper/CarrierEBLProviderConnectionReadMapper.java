package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.model.EBLProviderInfo;
import com.inttra.mercury.eblproviders.persistence.typehandler.PreferredEblCodeTypeHandler;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.util.StringListTypeHandler;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarrierEBLProviderConnectionReadMapper {

    @Select("SELECT\n" +
            "    id.value as scacCode,\n" +
            "    GROUP_CONCAT(DISTINCT ep.name ORDER BY ep.id SEPARATOR ',') as eblProviderNames,\n" +
            "    GROUP_CONCAT(DISTINCT ep.code ORDER BY ep.id SEPARATOR ',') as eblProviderCodes\n" +
            "FROM Network.Carrier_EBLProvider_Connection cec\n" +
            "INNER JOIN Network.NetworkParticipant np ON (cec.carrierNetworkParticipantId = np.Id)\n" +
            "INNER JOIN Network.Identifier id ON (np.Id = id.NetworkParticipantId and id.type = 'scacCode')\n" +
            "INNER JOIN Network.EBLProvider ep ON (cec.eblProviderId = ep.id)\n" +
            "WHERE cec.active = 1 AND ep.active = 1\n" +
            "GROUP BY id.value, cec.carrierNetworkParticipantId\n" +
            "ORDER BY id.value")
    @Results(id = "CarrierEblProviderResult", value = {
            @Result(property = "carrierScac", column = "scacCode"),
            @Result(property = "eblProviders", column = "eblProviderNames", javaType = List.class, typeHandler = StringListTypeHandler.class),
            @Result(property = "eblProviderCodes", column = "eblProviderCodes", javaType = List.class, typeHandler = StringListTypeHandler.class)
    })
    @Deprecated
    List<CarrierEblProvider> findAllActiveCarrierEblProviders();

    /**
     * Get all active carrier eBL providers with EBLProviderInfo structure (name-value pairs).
     * Uses @Many annotation pattern like subdivision mapper with List<Aka>.
     * This follows the exact same pattern - separate query for each carrier's providers.
     * This is the recommended approach for the /carrier/eblprovidersinfo endpoint.
     *
     * @return list of carrier eBL provider information with EBLProviderInfo objects
     */
    @Select("SELECT DISTINCT id.value AS carrierScac, np.Id as networkParticipantId " +
            " FROM Network.Carrier_EBLProvider_Connection cec " +
            " INNER JOIN Network.NetworkParticipant np ON (cec.carrierNetworkParticipantId = np.Id) " +
            " INNER JOIN Network.Identifier id ON (cec.carrierNetworkParticipantId = id.NetworkParticipantId AND id.type = 'scacCode') " +
            " INNER JOIN Network.EBLProvider ep ON (cec.eblProviderId = ep.id) " +
            " WHERE np.status = 'Active' AND cec.active = 1 AND ep.active = 1 and np.Id = #{networkParticipantId} " +
            " ORDER BY id.value")
    @Results(id = "CarrierEblProviderInfoResult", value = {
            @Result(property = "carrierScac", column = "carrierScac"),
            @Result(property = "eblProviders", column = "networkParticipantId", javaType = List.class,
                    many = @Many(select = "getEblProviders"))
    })
    List<CarrierEblProviderInfo> findCarrierEblProvidersInfo(@Param("networkParticipantId") Long networkParticipantId);

    /**
     * Get EBL providers for a specific carrier SCAC code.
     * This is called by @Many annotation for each carrier.
     * Similar to getAka in subdivision mapper.
     *
     * @param networkParticipantId carrier network participant ID
     * @return EBLProviderInfo object with name and value
     */
    @Select("SELECT ep.name AS name, ep.code AS inttraCode, ep.dcsaCode AS dcsaCode, ect.name AS preferredEblCodeType " +
            " FROM Network.Carrier_EBLProvider_Connection cec"  +
            " INNER JOIN Network.EBLProvider ep ON (cec.eblProviderId = ep.id) " +
            " INNER JOIN Network.EBLProviderCodeType ect ON ect.id = cec.preferredEBLProviderCodeId " +
            " WHERE cec.active = 1 AND ep.active = 1 AND cec.carrierNetworkParticipantId = #{networkParticipantId} " +
            " ORDER BY ep.id ")
        @Results(id = "EblProviderInfoResult", value = {
                @Result(property = "name", column = "name"),
                @Result(property = "inttraCode", column = "inttraCode"),
                @Result(property = "dcsaCode", column = "dcsaCode"),
                @Result(property = "preferredEblCodeType", column = "preferredEblCodeType", typeHandler = PreferredEblCodeTypeHandler.class)
        })
    List<EBLProviderInfo> getEblProviders(Long networkParticipantId);

}

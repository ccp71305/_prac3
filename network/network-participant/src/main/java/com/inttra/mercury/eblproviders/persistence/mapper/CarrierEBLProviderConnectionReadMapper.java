package com.inttra.mercury.eblproviders.persistence.mapper;

import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.util.StringListTypeHandler;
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
    List<CarrierEblProvider> findAllActiveCarrierEblProviders();

}

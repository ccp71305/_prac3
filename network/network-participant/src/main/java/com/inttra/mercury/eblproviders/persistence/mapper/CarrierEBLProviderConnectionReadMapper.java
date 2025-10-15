package com.inttra.mercury.eblproviders.persistence.mapper;

import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.util.StringListTypeHandler;
import java.util.List;

public interface CarrierEBLProviderConnectionReadMapper {

    @Select("""
            SELECT
                id.value as scacCode,
                GROUP_CONCAT(DISTINCT ep.name ORDER BY ep.name SEPARATOR ',') as eblProviderNames,
                GROUP_CONCAT(DISTINCT ep.code ORDER BY ep.code SEPARATOR ',') as eblProviderCodes
            FROM Network.Carrier_EBLProvider_Connection cec
            INNER JOIN Network.NetworkParticipant np ON (cec.carrierNetworkParticipantId = np.Id)
            INNER JOIN Network.Identifier id ON (np.Id = id.NetworkParticipantId and id.type = 'scacCode')
            INNER JOIN Network.EBLProvider ep ON (cec.eblProviderId = ep.id)
            WHERE cec.active = 1 AND ep.active = 1
            GROUP BY id.value, cec.carrierNetworkParticipantId
            ORDER BY id.value
            """)
    @Results(id = "CarrierEblProviderResult", value = {
            @Result(property = "carrierScac", column = "scacCode"),
            @Result(property = "eblProviders", column = "eblProviderNames", javaType = List.class, typeHandler = StringListTypeHandler.class),
            @Result(property = "eblProviderCodes", column = "eblProviderCodes", javaType = List.class, typeHandler = StringListTypeHandler.class)
    })
    List<CarrierEblProvider> findAllActiveCarrierEblProviders();

}

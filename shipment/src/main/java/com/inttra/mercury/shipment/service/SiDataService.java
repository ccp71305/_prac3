package com.inttra.mercury.shipment.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.shipment.client.NetworkParticipantServiceClient;
import com.inttra.mercury.shipment.client.rto.CarrierData;
import com.inttra.mercury.shipment.mapper.RestMapper;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import com.inttra.mercury.shipment.persistence.ShipmentSiDao;
import com.inttra.mercury.shipment.rto.Si;
import java.util.List;

/**
 *
 *
 */
@Singleton
public class SiDataService {

    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ShipmentSiDao shipmentSiDao;

    @Inject
    public SiDataService(NetworkParticipantServiceClient networkParticipantServiceClient, ShipmentSiDao ShipmentSiDao) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.shipmentSiDao = ShipmentSiDao;
    }

    public List<Si> searchSiDataByScac(String billOfLadingNumber, String scac, String source) {
        CarrierData carrierData = networkParticipantServiceClient.getCarrierDataByScac(scac);
        return searchSiDataByInttraCompanyId(billOfLadingNumber, carrierData.getInttraCompanyId(), source);
    }

    public List<Si> searchSiDataByInttraCompanyId(String billOfLadingNumber, String inttraCompanyId, String source) {
        List<DynamoDBShipmentSi> siData = shipmentSiDao.getByInttraCompanyIdBillOfLading(inttraCompanyId, billOfLadingNumber);
        return RestMapper.mapSiData(siData);
    }
}

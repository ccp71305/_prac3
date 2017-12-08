package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class CarrierServiceDao {
    private final CarrierServiceMapper carrierServiceMapper;

    @Inject
    public CarrierServiceDao(CarrierServiceMapper carrierServiceMapper) {
        this.carrierServiceMapper = carrierServiceMapper;
    }

    public List<CarrierService> getCarrierServices(int carrierParticipantId) {
        return carrierServiceMapper.getCarrierServices(carrierParticipantId);
    }

    public List<CarrierService> getCarrierServicesByName(Integer carrierParticipantId, String serviceName) {
        return carrierServiceMapper.getCarrierServiceByName(carrierParticipantId, serviceName);
    }

    public CarrierService getServiceById(int id) {
        return carrierServiceMapper.getServiceById(id);
    }

    public List<CarrierService> getCarrierServicesByTradeLane(int carrierParticipantId, Continent from, Continent to) {
        return carrierServiceMapper.getServicesByTradeLane(carrierParticipantId, from, to);
    }

}

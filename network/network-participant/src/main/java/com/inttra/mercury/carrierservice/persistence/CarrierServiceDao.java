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

    public CarrierService getCarrierServiceById(int id) {
        return carrierServiceMapper.getCarrierServiceById(id);
    }

    public List<CarrierService> getCarrierServicesByTradeLane(int carrierParticipantId, Continent from, Continent to) {
        return carrierServiceMapper.getCarrierServicesByTradeLane(carrierParticipantId, from, to);
    }

    public List<CarrierService> getCarrierServicesByPorts(int loadLocationId, int dischargeLocationId, Integer carrierParticipantId) {
        return carrierServiceMapper.getCarrierServicesByPorts(loadLocationId, dischargeLocationId, carrierParticipantId);
    }
}

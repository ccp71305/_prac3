package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;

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

    public CarrierService getServiceById(int id) {
        return carrierServiceMapper.getServiceById(id);
    }
}

package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;

import javax.inject.Inject;
import java.util.List;

public class CarrierServiceDao {
    private final CarrierServiceMapper carrierServiceMapper;

    @Inject
    public CarrierServiceDao(CarrierServiceMapper carrierServiceMapper) {
        this.carrierServiceMapper = carrierServiceMapper;
    }

    public List<CarrierService> getCarrierServices(int participantId) {
        return carrierServiceMapper.getCarrierServices(participantId);
    }
}

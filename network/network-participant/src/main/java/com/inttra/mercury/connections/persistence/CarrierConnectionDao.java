package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CarrierConnectionDao {

    private CarrierConnectionMapper mapper;

    @Inject
    public CarrierConnectionDao(CarrierConnectionMapper mapper) {
        this.mapper = mapper;
    }

    public List<NetworkParticipant> getAvailableCarrier(String customerRegisteredCountry) {
        return mapper.getAvailableCarriers(customerRegisteredCountry);
    }
}

package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;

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

    public Optional<LOAFile> getLoaFile(int fileId) {
        return Optional.ofNullable(getLoaFileInternal(fileId));
    }

    private LOAFile getLoaFileInternal(int fileId) {
        return mapper.getLOAFile(fileId);
    }

    public LOAFile addLoaFile(LOAFile loaFile) {
        mapper.insertLoaFile(loaFile);
        return getLoaFileInternal(loaFile.getId());
    }

    public LOAFile updateLoaFile(LOAFile loaFile) {
        if(getLoaFile(loaFile.getId()).isPresent()) {
            mapper.updateLoaFile(loaFile);
            return mapper.getLOAFile(loaFile.getId());
        }
        else {
            throw new NotFoundException("No LOA file found for ID: " + loaFile.getId());
        }
    }

    public void deleteLoaFile(int fileId) {
        if(getLoaFile(fileId).isPresent()) {
            mapper.deleteLoaFile(fileId);
        }
        else {
            throw new NotFoundException("No LOA file found for ID: " + fileId);
        }
    }
}

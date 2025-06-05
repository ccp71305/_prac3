package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Singleton
public class PortPairDao {
    private PortPairMapper portPairMapper;

    @Inject
    public PortPairDao(PortPairMapper portPairMapper) {
        this.portPairMapper = portPairMapper;
    }

    public List<PortPair> getAllCarrierPortPairs() {
        List<PortPair> portPairs = portPairMapper.selectAll();
        if (portPairs != null) {
            return portPairs;
        }
        return Collections.emptyList();
    }

    public List<PortPair> getPortPairs(String scac, String loadPortUnCode, String destinationPortUnCode, Boolean supportedByCarrier) {
        List<PortPair> portPairList = portPairMapper.select(scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier);
        if (portPairList != null) {
            return portPairList;
        }
        return Collections.emptyList();
    }

    public Optional<PortPair> getCarrierPortPairById(Integer id) {
        PortPair portPair = portPairMapper.selectById(id);
        return Optional.ofNullable(portPair);
    }

    public int addPortPair(PortPair portPair, String userId) {
        portPair.setCreatedBy(userId);
        portPair.setLastModifiedBy(userId);
        return portPairMapper.insertPortPair(portPair);
    }

    public int updateSupportedByCarrier(PortPair portPair) {
        return portPairMapper.updateSupportedByCarrier(portPair);
    }

    public int updateRequestPayload(PortPair portPair) {
        return portPairMapper.updateRequestPayload(portPair);
    }
    public int deletePortPair(Integer id) {
        return portPairMapper.delete(id);
    }

    public Set<String> getScacsFromPortpair() {

        Set<String> scacs = portPairMapper.selectUniqueScacsFromPortpair();
        return scacs;
    }
}

package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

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

    public List<PortPair> getPortPairs(PortPair portPair) {
        List<PortPair> portPairList = portPairMapper.select(portPair);
        if (portPairList != null) {
            return portPairList;
        }
        return Collections.emptyList();
    }

    public Optional<PortPair> getCarrierPortPairById(Integer id) {
        PortPair portPair = portPairMapper.selectById(id);
        if (portPair != null) {
            return Optional.of(portPair);
        }
        return Optional.empty();
    }

    public void addPortPair(PortPair portPair, String userId) {
        portPair.setCreatedBy(userId);
        portPair.setLastModifiedBy(userId);
        portPairMapper.insertPortPair(portPair);
    }

    public void updatePortPair(PortPair portPair) {
        portPairMapper.updatePortPair(portPair);
    }

    public void deletePortPair(Integer id) {
        portPairMapper.delete(id);
    }
}

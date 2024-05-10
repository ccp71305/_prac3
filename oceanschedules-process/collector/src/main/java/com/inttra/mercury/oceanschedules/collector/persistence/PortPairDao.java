package com.inttra.mercury.oceanschedules.collector.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class PortPairDao {
    private PortPairMapper portPairMapper;

    @Inject
    public PortPairDao(PortPairMapper portPairMapper) {
        this.portPairMapper = portPairMapper;
    }



    public int updatePortPair(PortPair portPair,String status,String errorMessage,String responseStatus) {
        LocalDateTime dateTime=LocalDateTime.now(Clock.systemUTC());
        java.sql.Date currentDate=java.sql.Date.valueOf(dateTime.toLocalDate());
        return portPairMapper.updatePortPair(portPair.getId(),status,errorMessage,currentDate,responseStatus);
    }

}

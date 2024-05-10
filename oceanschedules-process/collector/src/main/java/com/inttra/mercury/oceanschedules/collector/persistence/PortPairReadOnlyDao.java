package com.inttra.mercury.oceanschedules.collector.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Singleton
public class PortPairReadOnlyDao {
    private PortPairReadOnlyMapper portPairReadOnlyMapper;

    @Inject
    public PortPairReadOnlyDao(PortPairReadOnlyMapper portPairReadOnlyMapper) {
        this.portPairReadOnlyMapper = portPairReadOnlyMapper;
    }



    public List<PortPair> collectPortPairs(List<String> scacs) {
        LocalDateTime dateTime=LocalDateTime.now(Clock.systemUTC());
        java.sql.Date currentDate=java.sql.Date.valueOf(dateTime.toLocalDate());
        List<PortPair> portPairs = portPairReadOnlyMapper.collectPortPairs(scacs,currentDate);
        if (portPairs != null) {
            return portPairs;
        }
        return Collections.emptyList();
    }


    public boolean isEnabled (String externalServiceName){

        return portPairReadOnlyMapper.isEnabled(externalServiceName);
    }

    public List<PortPair> collectRetryPortPairs(List<String> scacs,List<String> errorCodes) {

        return portPairReadOnlyMapper.collectRetryPortPairs(scacs,errorCodes);
    }
}

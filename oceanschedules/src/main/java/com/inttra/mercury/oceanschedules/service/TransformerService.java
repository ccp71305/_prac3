package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.transformation.DefaultOceanSchedulesTransformer;
import com.inttra.mercury.oceanschedules.transformation.OceanSchedulesTransformer;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * handles transformation of schedules data from various sources to internal
 * Schedule.class object
 *
 */
@Slf4j
public class TransformerService {

    public TransformerService() {
    }

    public List<Schedule> transformDefaultCarrierSchedules(ServiceDiscoveryConfig serviceDiscoveryConfig, List<Map> scheduleData) {
        DefaultOceanSchedulesTransformer defaultOceanSchedulesTransformer = new DefaultOceanSchedulesTransformer();
        List<Schedule> transformedSchedules = defaultOceanSchedulesTransformer.transform(scheduleData);
        return transformedSchedules;
    }
    
    public List<Schedule> transformCarrierSchedules(ServiceDiscoveryConfig serviceDiscoveryConfig, List<Map> scheduleData) {
        //TODO resolve carrier owner and instantiate proper transformer
        OceanSchedulesTransformer carrierOceanSchedulesTransformer = new DefaultOceanSchedulesTransformer();
            List<Schedule> transformedSchedules = carrierOceanSchedulesTransformer.transform(scheduleData);
        return transformedSchedules;
    }
}

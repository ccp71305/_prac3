package com.inttra.mercury.oceanschedules.transformation;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;
import java.util.Map;


/**
 * transformer interface to map carrier schedule data to internal representation
 *
 */
public interface OceanSchedulesTransformer {
    
    public List<Schedule> transform(List<Map> schedules);
    
}

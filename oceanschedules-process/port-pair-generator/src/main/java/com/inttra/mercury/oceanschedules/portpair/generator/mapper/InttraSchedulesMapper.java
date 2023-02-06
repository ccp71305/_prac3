package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;

import java.util.List;
import java.util.Set;

public interface InttraSchedulesMapper {

    List<String> getScacCodes();

    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse);

}

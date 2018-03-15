package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a list of Edifact Schedules - Used for object mapping
 */
@Data
@NoArgsConstructor
public class EdifactScheduleWrapper implements Serializable {
    List<EdifactSchedule> schedules;
}


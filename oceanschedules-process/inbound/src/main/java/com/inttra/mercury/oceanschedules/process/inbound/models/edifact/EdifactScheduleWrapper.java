package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a list of Edifact Schedules - Used for object mapping
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactScheduleWrapper implements Serializable {
    List<EdifactSchedule> schedules;
}


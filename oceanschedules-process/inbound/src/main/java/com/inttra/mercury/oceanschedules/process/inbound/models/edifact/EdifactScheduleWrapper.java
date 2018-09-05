package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Holds a list of Edifact Schedules - Used for object mapping
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactScheduleWrapper implements Serializable {

    List<EdifactSchedule> schedules;
}

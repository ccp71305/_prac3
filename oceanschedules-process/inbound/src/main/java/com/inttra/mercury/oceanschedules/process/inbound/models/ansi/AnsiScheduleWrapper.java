package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a list of Ansi Schedules - Used for object mapping
 */
@Data
@NoArgsConstructor
public class AnsiScheduleWrapper implements Serializable {
    List<AnsiSchedule> schedules;
}


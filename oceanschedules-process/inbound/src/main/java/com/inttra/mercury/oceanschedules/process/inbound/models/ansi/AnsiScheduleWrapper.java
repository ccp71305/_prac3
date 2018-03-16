package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a list of Ansi Schedules - Used for object mapping
 */
@Getter
@Setter
@NoArgsConstructor
public class AnsiScheduleWrapper implements Serializable {
    List<AnsiSchedule> schedules;
}


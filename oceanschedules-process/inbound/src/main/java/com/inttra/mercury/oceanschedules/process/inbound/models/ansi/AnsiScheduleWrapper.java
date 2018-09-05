package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Holds a list of Ansi Schedules - Used for object mapping
 */
@Getter
@Setter
@NoArgsConstructor
public class AnsiScheduleWrapper implements Serializable {

    List<AnsiSchedule> schedules;
}

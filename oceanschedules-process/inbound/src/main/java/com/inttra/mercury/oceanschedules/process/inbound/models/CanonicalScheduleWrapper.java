package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
public class CanonicalScheduleWrapper implements Serializable {
    List<CanonicalSchedule> schedule;
}

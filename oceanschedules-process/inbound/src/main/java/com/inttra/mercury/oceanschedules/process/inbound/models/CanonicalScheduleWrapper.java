package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a list of Canonical Schedule Objects POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class CanonicalScheduleWrapper implements Serializable {
    List<CanonicalSchedule> schedule;
}

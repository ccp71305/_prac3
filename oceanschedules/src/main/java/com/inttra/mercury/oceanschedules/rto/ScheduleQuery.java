package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;


/**
 * json contract 'query' object for the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScheduleQuery {

    private Bool bool;
}

package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;
import java.util.Map;


/**
 * This class handles enrichment of hamburg sud schedule data
 *
 */
public class HamburgSudScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;
    
    public HamburgSudScheduleEnrichmentFunction(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }
    
    @Override
    public void accept(List<Schedule> scheduleData, Map<String, Object> requestQueryParams) {
        applyGeographyEnrichment(scheduleData);
    }

    private void applyGeographyEnrichment(List<Schedule> scheduleData) {
        //extract geography unlocCodes from all transport legs in all schedules
        //add geography data to all transport legs
        //update transport legs based on calculated transshipments
        //update parent schedule object with arrival and departure data based on first and last leg
    }

}

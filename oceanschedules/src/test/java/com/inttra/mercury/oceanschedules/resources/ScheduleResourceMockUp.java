package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import com.inttra.mercury.test.MockUpBase;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;


/**
 * Handles the creation of mock objects used with the ScheduleResourceTest class
 *
 */
public class ScheduleResourceMockUp extends MockUpBase {

    private List<Schedule> schedules;
    
    public ScheduleResourceMockUp() {
        schedules = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1001");
        schedules.add(schedule);
    }
    
    public void initializeGetSchedulesNullServiceFilterMapMockUp(UriInfo uriInfo) {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
                return schedules;
            }
        };
        new Expectations() {{
            uriInfo.getQueryParameters();
            result = populateRequiredQueryParams();
            times = 0;
        }};
    }
    
    public void initializeGetSchedulesNullServiceResponseMockUp(UriInfo uriInfo) {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
                return null;
            }
        };
        new Expectations() {{
            uriInfo.getQueryParameters();
            result = populateRequiredQueryParams();
        }};
    }
    
    public void initializeGetSchedulesNullServiceFilterMapNullResponseMockUp(UriInfo uriInfo) {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
                return null;
            }
        };
        new Expectations() {{
            uriInfo.getQueryParameters();
            result = populateRequiredQueryParams();
            times = 0;
        }};
    }
    
    public void initializeGetSchedulesSuccessMockUp(UriInfo uriInfo) {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
                return schedules;
            }
        };
        new Expectations() {{
            uriInfo.getQueryParameters();
            result = populateRequiredQueryParams();
        }};
    }
    
    public void initializeGetSchedulesServiceExceptionMockUp(UriInfo uriInfo) {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
                throw new MercuryUuidException();
            }
        };
        new Expectations() {{
            uriInfo.getQueryParameters();
            result = populateRequiredQueryParams();
        }};
    }
    
    public List<Schedule> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<Schedule> schedules) {
        this.schedules = schedules;
    }
}

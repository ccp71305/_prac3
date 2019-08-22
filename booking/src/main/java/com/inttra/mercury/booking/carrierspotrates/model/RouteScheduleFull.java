package com.inttra.mercury.booking.carrierspotrates.model;


import java.util.List;

public class RouteScheduleFull {

    private String productId;
    private String productSequence;
    private Location fromLocation;
    private Location toLocation;
    private Vessel vessel;
    private String voyageNumber;
    private String transitTime;
    private List<ScheduleDetail> scheduleDetails;

}

package com.inttra.mercury.oceanschedules.process.common.model;

public enum ScheduleSourceType {
    EDI("EDI"),

    API("API");

    private final String scheduleSource;

    ScheduleSourceType(String scheduleSource) {
        this.scheduleSource = scheduleSource;
    }

    public String getScheduleSource() {
        return this.scheduleSource;
    }


}

package com.inttra.mercury.selfservicereportsengine.engine.enums;

import com.google.common.base.Strings;
import lombok.Getter;

public enum EmailType {

    DnD( "DnD Email","DetentionDemurrageNotificationEmail", "\"Detention and Demurrage alert mail\" was sent to email address %s"),
    ABR("Auto BK Reminder Email","AutoBookingReminderEmail", "\"Auto Booking Reminder\" was sent to email address %s"),
    GEN("SSR General Notification Email","GeneralNotificationEmail", "\"SSR Notification\" was sent to email address %s"),

    SID_CUS("Si Detail Report","SIDetailReortCus", "\"SI Detail Report\" was sent to email address %s"),
    SID_CAR("Si Detail Report","SIDetailReortCar","\"SI Detail Report\" was sent to email address %s");

    @Getter
    private String templateName;

    @Getter
    private String description;

    @Getter
    private String emailLogFormat;

    private EmailType(String description, String templateName, String emailLogFormat) {
        this.templateName = templateName;
        this.description = description;
        this.emailLogFormat = emailLogFormat;

    }

    public static EmailType fromString(String emailType) {
        if(!Strings.isNullOrEmpty(emailType)) {
            return EmailType.valueOf(emailType.toUpperCase().trim());
        }
        throw new IllegalArgumentException("Invalid EmailType");
    }
}

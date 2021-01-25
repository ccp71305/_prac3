package com.inttra.mercury.networkparticipant.model;

public enum MigratedStatus {

    NotMigrated (0,false,false,false,false,false),
    UI (2,true,false,false,false,false),
    UI_EDIFACT_XML (1,true,true,false,false,false),
    UI_EDIFACT_XML_ANSI (3,true,true,true,false,false),
    UI_EDIFACT_XML_DESKTOP (4,true,true,false,true,false),
    UI_EDIFACT_XML_ANSI_DESKTOP (5,true,true,true,true,false),
    UI_EDIFACT_XML_ANSI_DESKTOP_SO (6,true,true,true,true,true),
    SI_SUBSCRIPTION_MIGRATED (7,true,true,true,true,true);


    public int migrationValue;
    public boolean isUIMigrated;
    public boolean isEDIAndXMLMigrated;
    public boolean isANSIMigrated;
    public boolean isDesktopMigrated;
    public boolean isSOMigrated;


    MigratedStatus(int migrationValue,
                   boolean isUIMigrated,
                   boolean isEDIAndXMLMigrated,
                   boolean isANSIMigrated,
                   boolean isDesktopMigrated,
                   boolean isSOMigrated) {
        this.migrationValue = migrationValue;
        this.isUIMigrated = isUIMigrated;
        this.isEDIAndXMLMigrated = isEDIAndXMLMigrated;
        this.isANSIMigrated = isANSIMigrated;
        this.isDesktopMigrated = isDesktopMigrated;
        this.isSOMigrated = isSOMigrated;
    }
}

package com.inttra.mercury.packagetype.model;

import com.inttra.mercury.model.Status;

import java.util.Date;

public class PackageType {

    private int id;
    private String standardName;
    private String shortName;
    private String description;
    private String edifactCode;
    private String x12Code;
    private String xmlCode;
    private Status StatusCode;
    private Date lastModifiedDate;
    private String lastModifiedBy;

}

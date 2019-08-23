package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Location {
    private String siteGeoId;
    private String siteName;
    private String rkstCode;
    private String date;
    private String time;
}

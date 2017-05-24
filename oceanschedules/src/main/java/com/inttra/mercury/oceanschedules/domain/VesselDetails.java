package com.inttra.mercury.oceanschedules.domain;

import lombok.Data;

import java.time.ZonedDateTime;

/**
 * rest contract object supporting vessel details
 *
 */
@Data
public class VesselDetails {
    private int vesselId;		    // Internal unique identifier for a vessel
    private String name;		    // Name of vessel
    private String imo;			    // Lloyds number/IMO Number
    private String owner;		    // Entity owning the vessel
    private String operator;		// Entity operating the vessel
    private String flag;		    // Country flag of the vessel
    private int yearBuilt;		    // Year the vessel was built
    private int teuCount;		    // Count of TEU
    private float grossTonnage;		// Gross tonnage capacity
    private float netTonnage;		// Net tonnagecapacity
    private float length;		    // Length of vessel
    private float width;		    // Width of vessel
    private String carbonFootprint;	// Carbon footprint of vessel
}


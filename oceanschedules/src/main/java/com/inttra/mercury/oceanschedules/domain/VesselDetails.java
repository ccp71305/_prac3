package com.inttra.mercury.oceanschedules.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

/**
 * rest contract object supporting vessel details
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VesselDetails {
    private String vesselName;            // Name of vessel
    private String imo;                  // Lloyds number/IMO Number
    private String operator;             // Entity operating the vessel
    private String callSign;             // Identifier used for radio communications
    private String flagName;             // Flag for country of registry
    private int yearBuilt;               // Year the vessel was built
    private String groupBeneficialOwner; // parent company of the Registered Owner
    private int teuCount;                // Count of TEU
    private float grossTonnage;          // Gross tonnage capacity
    private float length;                // Length of vessel
    private float width;                 // Width of vessel
    private String owner;                // Entity owning the vessel
    private String vesselStatus;         // Current state of vessel (active, dead, on order, etc)
    private Date vesselStatusDate;       // Current state of vessel (active, dead, on order, etc)
    private String previousVesselName;   // Previous vessel name
    private String vesselTypeGroup;      // Category of vessel type
    private String registryPort;         // Port of registry
    private float draughtHeight;         // Hull to water line height
    private int vesselId;              // Internal unique identifier for a vessel
    private String carbonFootprint;      // Carbon footprint of vessel
    private float netTonnage;            // Net tonnagecapacity
}


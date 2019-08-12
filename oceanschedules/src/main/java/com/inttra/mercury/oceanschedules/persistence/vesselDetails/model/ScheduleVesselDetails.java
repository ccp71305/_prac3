package com.inttra.mercury.oceanschedules.persistence.vesselDetails.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * rest contract object supporting vessel details
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleVesselDetails {
    private String vesselName;           // Name of vessel
    private String imoNumber;            // Lloyds number/IMO Number
    private String operator;             // Entity operating the vessel
    private String callSign;             // Identifier used for radio communications
    private String flagName;             // Flag for country of registry
    private String yearBuilt;               // Year the vessel was built
    private String groupBeneficialOwner; // parent company of the Registered Owner
    private int teuCount;                // Count of TEU
    private int grossTonnage;          // Gross tonnage capacity
    private float length;                // Length of vessel
    private float breadth;               // Width of vessel
    private String registeredOwner;      // Entity owning the vessel
    private String vesselStatus;         // Current state of vessel (active, dead, on order, etc)
    private String vesselStatusDate;     // Current state of vessel (active, dead, on order, etc)
    private String previousVesselName;   // Previous vessel name
    private String vesselTypeGroup;      // Category of vessel type
    private String registryPort;         // Port of registry
    private float draught;               // Hull to water line height
}


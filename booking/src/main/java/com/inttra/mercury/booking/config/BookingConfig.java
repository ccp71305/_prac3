package com.inttra.mercury.booking.config;

import com.inttra.mercury.config.ApplicationConfiguration;

public class BookingConfig extends ApplicationConfiguration {

    private String regionEndpoint;

    private String signingRegion;

    private String environment;

    private Long readCapacityUnits = 25L;

    private Long writeCapacityUnits = 25L;

    public String getRegionEndpoint() {
        return regionEndpoint;
    }

    public void setRegionEndpoint(String regionEndpoint) {
        this.regionEndpoint = regionEndpoint;
    }

    public String getSigningRegion() {
        return signingRegion;
    }

    public void setSigningRegion(String signingRegion) {
        this.signingRegion = signingRegion;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public Long getReadCapacityUnits() {
        return readCapacityUnits;
    }

    public void setReadCapacityUnits(Long readCapacityUnits) {
        this.readCapacityUnits = readCapacityUnits;
    }

    public Long getWriteCapacityUnits() {
        return writeCapacityUnits;
    }

    public void setWriteCapacityUnits(Long writeCapacityUnits) {
        this.writeCapacityUnits = writeCapacityUnits;
    }

}

package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OSMaintenanceServiceException extends RuntimeException {

    public OSMaintenanceServiceException() {
        super();
    }

    public OSMaintenanceServiceException(String message) {
        super(message);
    }
}

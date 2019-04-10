package com.inttra.pi.booking;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BookingPIApplicationConfig extends ApplicationConfiguration {
    private boolean swaggerEnabled;
}
package com.inttra.mercury.cam.config;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class BookingNoticePollerConfig {

    @NotNull
    private Integer bookingNoticePollIntervalInSec;

    @NotNull
    @Min(1)
    private Integer auditProcessQueryLimit;

    @NotNull
    private Integer defaultLastAuditProcessId;
}

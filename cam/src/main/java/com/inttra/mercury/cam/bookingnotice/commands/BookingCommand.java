package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.Builder;
import lombok.Value;

public interface BookingCommand {
    String getBookingNoticeId();

    TenantContext getTenantContext();

    @Value
    @Builder
    class ReleaseAllMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingTerminationId;
    }

    @Value
    @Builder
    class ConfirmAllMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingConfirmationId;
    }


    @Value
    @Builder
    class ConfirmOneReleaseRestMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingAmendId;
        private String bookingConfirmationId;
        private int bookedTeuQuantity;
    }

    @Value
    @Builder
    class Validate implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Value
    @Builder
    class MatchAllocations implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Value
    @Builder
    class MatchSupply implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Value
    @Builder
    class ProcessState implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }
}

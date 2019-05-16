package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public interface BookingCommand {
    String getBookingNoticeId();

    TenantContext getTenantContext();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class ReleaseAllMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingTerminationId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class ConfirmAllMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingConfirmationId;
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class ConfirmOneReleaseRestMatches implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
        private String bookingAmendId;
        private String bookingConfirmationId;
        private int bookedTeuQuantity;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class Validate implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class MatchAllocations implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class MatchSupply implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    class ProcessState implements BookingCommand {
        private TenantContext tenantContext;
        private String bookingNoticeId;
    }
}

package com.inttra.mercury.cam.bookingnotice.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.converter.JacksonConvertedJson;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@JsonTypeInfo(use = NAME, include = PROPERTY)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BookingEvent.AllocationMatched.class, name = "AllocationMatched"),
        @JsonSubTypes.Type(value = BookingEvent.AllocationMatchConfirmed.class, name = "AllocationMatchConfirmed"),
        @JsonSubTypes.Type(value = BookingEvent.AllocationMatchReleased.class, name = "AllocationMatchReleased"),
        @JsonSubTypes.Type(value = BookingEvent.SupplyMatched.class, name = "SupplyMatched"),
        @JsonSubTypes.Type(value = BookingEvent.SupplyMatchConfirmed.class, name = "SupplyMatchConfirmed"),
        @JsonSubTypes.Type(value = BookingEvent.SupplyMatchReleased.class, name = "SupplyMatchReleased"),
        @JsonSubTypes.Type(value = BookingEvent.Terminated.class, name = "Terminated"),
        @JsonSubTypes.Type(value = BookingEvent.AmendConfirmed.class, name = "AmendConfirmed"),
        @JsonSubTypes.Type(value = BookingEvent.ExternallyConfirmed.class, name = "ExternallyConfirmed"),
        @JsonSubTypes.Type(value = BookingEvent.InttraConfirmed.class, name = "InttraConfirmed"),
        @JsonSubTypes.Type(value = BookingEvent.Rejected.class, name = "Rejected"),
})
@JacksonConvertedJson(targetType = BookingEvent.class)
public interface BookingEvent extends TenantSpecific {
    TenantContext getTenantContext();

    String getParentBookingRequestId();

    String getSourceBookingNoticeId();

    void visit(BookingEventHandler handler);

    @Override
    @JsonIgnore
    default int getGlobalParticipantId() {
        if (getTenantContext() != null) {
            return getTenantContext().getGlobalParticipantId();
        }
        return TenantContextFactory.SYSTEM_TENANT_ID;
    }

    @Data
    @Builder
    class AllocationMatched implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String uniqueMatchId;
        private String allocationId;
        private String supplyId;
        private String forecastId;
        private String freightForwarderReference;
        private String contractId;
        private ContainerType containerType;
        private Container container;
        private int allocationTeuQuantity;
        private int bookedTeuQuantity;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAllocationMatched(this);
        }
    }

    @Data
    @Builder
    class AllocationMatchConfirmed implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String uniqueMatchId;
        private String allocationId;
        private String supplyId;
        private String forecastId;
        private String freightForwarderReference;
        private String contractId;
        private int bookedTeuQuantity;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAllocationMatchConfirmed(this);
        }
    }

    @Data
    @Builder
    class AllocationMatchReleased implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String uniqueMatchId;
        private String allocationId;
        private String supplyId;
        private String forecastId;
        private String contractId;
        private String freightForwarderReference;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAllocationMatchReleased(this);
        }
    }

    @Data
    @Builder
    class SupplyMatched implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String supplyId;
        private String contractId;
        private String freightForwarderReference;
        private int bookedTeuQuantity;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onSupplyMatched(this);
        }
    }

    @Data
    @Builder
    class SupplyMatchConfirmed implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String supplyId;
        private String contractId;
        private String freightForwarderReference;
        private int bookedTeuQuantity;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onSupplyMatchConfirmed(this);
        }
    }

    @Data
    @Builder
    class SupplyMatchReleased implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String supplyId;
        private String contractId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onSupplyMatchReleased(this);
        }
    }

    @Data
    @Builder
    class Terminated implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onTerminated(this);
        }
    }

    @Data
    @Builder
    class InttraConfirmed implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private int bookedTeuQuantity;
        private List<Integer> containerTeus;
        private List<Container> containers;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onInttraConfirmed(this);
        }
    }

    @Data
    @Builder
    class ExternallyConfirmed implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onExternallyConfirmed(this);
        }
    }

    @Data
    @Builder
    class AmendConfirmed implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String confirmBookingNoticeId;
        private int bookedTeuQuantity;
        private List<Integer> containerTeus;
        private List<Container> containers;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAmendConfirmed(this);
        }
    }

    @Data
    @Builder
    class Rejected implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String freightForwarderReference;
        private List<String> reasons;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onRejected(this);
        }
    }
}

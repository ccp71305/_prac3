package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingEvent extends TenantSpecific {
    String getParentBookingRequestId();
    String getSourceBookingNoticeId();

    void visit(BookingEventHandler handler);

    @Value
    @Builder
    class AllocationMatched implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String allocationId;
        private String supplyId;
        private String forecastId;
        private ContainerType containerType;
        private Container container;
        private int bookedTeuQuantity;
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAllocationMatched(this);
        }
    }


    @Value
    @Builder
    class SupplyMatched implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String supplyId;
        private int bookedTeuQuantity;
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onSupplyMatched(this);
        }
    }

    @Value
    @Builder
    class Terminated implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onTerminated(this);
        }
    }

    @Value
    @Builder
    class InttraConfirmed implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private LocalDateTime created;
        private int bookedTeuQuantity;
        private List<Integer> containerTeus;
        private List<Container> containers;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onInttraConfirmed(this);
        }
    }

    @Value
    @Builder
    class ExternallyConfirmed implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onExternallyConfirmed(this);
        }
    }

    @Value
    @Builder
    class AmendConfirmed implements BookingEvent {
        private int globalParticipantId;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private LocalDateTime created;
        private int bookedTeuQuantity;
        private List<Integer> containerTeus;
        private List<Container> containers;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAmendConfirmed(this);
        }
    }
}

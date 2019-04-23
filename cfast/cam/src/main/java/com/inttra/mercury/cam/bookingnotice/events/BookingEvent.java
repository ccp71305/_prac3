package com.inttra.mercury.cam.bookingnotice.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.SupplyMatchPredicate;
import com.inttra.mercury.cam.contract.model.ContractUnit;
import com.inttra.mercury.cam.core.converter.JacksonConvertedJson;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.ws.rs.NotSupportedException;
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
        @JsonSubTypes.Type(value = BookingEvent.RequestAccepted.class, name = "RequestAccepted"),
        @JsonSubTypes.Type(value = BookingEvent.RequestRejected.class, name = "RequestRejected"),
        @JsonSubTypes.Type(value = BookingEvent.ConfirmAccepted.class, name = "ConfirmAccepted"),
        @JsonSubTypes.Type(value = BookingEvent.CancelAccepted.class, name = "CancelAccepted"),
        @JsonSubTypes.Type(value = BookingEvent.NoAllocationsMatched.class, name = "NoAllocationsMatched"),
        @JsonSubTypes.Type(value = BookingEvent.NoSupplyMatched.class, name = "NoSupplyMatched"),
        @JsonSubTypes.Type(value = BookingEvent.AllocationMatchPredicateResolved.class, name = "AllocationMatchPredicateResolved"),
        @JsonSubTypes.Type(value = BookingEvent.SupplyMatchPredicateResolved.class, name = "SupplyMatchPredicateResolved"),
        @JsonSubTypes.Type(value = BookingEvent.ConfirmRejected.class, name = "ConfirmRejected"),
        @JsonSubTypes.Type(value = BookingEvent.CancelRejected.class, name = "CancelRejected"),
        @JsonSubTypes.Type(value = BookingEvent.AmendAccepted.class, name = "AmendAccepted"),
        @JsonSubTypes.Type(value = BookingEvent.AmendRejected.class, name = "AmendRejected"),
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
    class AllocationMatchPredicateResolved implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private AllocationSearchCriteria allocationSearchCriteria;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAllocationMatchCriteriaResolved(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class NoAllocationsMatched implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String reason;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onNoAllocationMatched(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class NoSupplyMatched implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String reason;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onNoSupplyMatched(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
    class Terminated implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private BookingState terminationType;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onTerminated(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
    class RequestAccepted implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;

        private int carrierId;
        private String carrierName;

        private Seaport portOfLoad;
        private Seaport portOfDischarge;
        private YearAndWeek yearAndWeek;
        private CustomerUnit consignor;
        private CustomerUnit consignee;
        private ContractUnit contract;

        private List<Integer> containerTeus;
        private List<Container> containers;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onRequestAccepted(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class RequestRejected implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private String freightForwarderReference;
        private List<String> reasons;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        private Integer carrierId;
        private String carrierName;

        private Seaport portOfLoad;
        private Seaport portOfDischarge;

        private CustomerUnit consignor;

        private List<Integer> containerTeus;
        private List<Container> containers;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onRequestRejected(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class AmendAccepted implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAmendAccepted(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class AmendRejected implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;
        private List<String> reasons;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onAmendRejected(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class ConfirmAccepted implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onConfirmAccepted(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class ConfirmRejected implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;
        private List<String> reasons;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onConfirmRejected(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class CancelAccepted implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onCancelAccepted(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class CancelRejected implements BookingEvent {
        private TenantContext tenantContext;
        private String sourceBookingNoticeId;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;
        private List<String> reasons;

        @JsonIgnore
        @Override
        public String getParentBookingRequestId() {
            throw new NotSupportedException();
        }

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onCancelRejected(this);
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class SupplyMatchPredicateResolved implements BookingEvent {
        private TenantContext tenantContext;
        private String parentBookingRequestId;
        private String sourceBookingNoticeId;
        private SupplyMatchPredicate supplyMatchPredicate;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        private LocalDateTime created;

        @Override
        public void visit(BookingEventHandler handler) {
            handler.onSupplyMatchCriteriaResolved(this);
        }
    }
}

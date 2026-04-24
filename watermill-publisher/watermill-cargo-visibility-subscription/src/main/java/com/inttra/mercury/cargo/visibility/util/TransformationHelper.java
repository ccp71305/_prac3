package com.inttra.mercury.cargo.visibility.util;

import com.e2open.watermill.proto.logistics.CWReference;
import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.CWTransportMode;
import com.e2open.watermill.proto.logistics.CargowiseSubscription;
import com.e2open.watermill.proto.logistics.ClientType;
import com.e2open.watermill.proto.logistics.ContainerModeType;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.e2open.watermill.proto.logistics.MessageType;
import com.e2open.watermill.proto.logistics.SourceType;
import com.e2open.watermill.proto.logistics.SubscriptionMessage;
import com.e2open.watermill.proto.logistics.TransportLeg;
import com.e2open.watermill.proto.logistics.TransportType;
import com.google.protobuf.Timestamp;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.LocationDate;
import com.inttra.mercury.cargo.visibility.model.LocationDateType;
import com.inttra.mercury.cargo.visibility.model.ReferenceType;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TransformationHelper {

    // Monotonic counter to guarantee unique timestamps even within the same nanosecond
    private static final AtomicLong SEQUENCE_COUNTER = new AtomicLong(0);

    public static INTTRACWSubscriptionRequestChangeEvent buildSubscriptionRequest(CargoVisibilitySubscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("CargoVisibilitySubscription cannot be null");
        }

        String messageId = UUID.randomUUID().toString().toLowerCase();  // Generate unique message ID for correlation
        String versionId = UUID.randomUUID().toString().toLowerCase();
        SubscriptionMessage.Builder messageBuilder = buildSubscriptionMessage(subscription);

        Instant now = Instant.now();
        long seconds = now.getEpochSecond();
        // Add a monotonic sequence offset to nanos to guarantee uniqueness within the same instant
        int nanos = now.getNano() + (int) (SEQUENCE_COUNTER.incrementAndGet() % 1000);
        CargowiseSubscription.Builder visibilitySubscriptionBuilder = CargowiseSubscription.newBuilder()
                .setSubscription(messageBuilder.build())
                .setVersion(versionId)
                .setCreatedDate(Timestamp.newBuilder()
                        .setSeconds(seconds)
                        .setNanos(nanos)
                        .build())
                .setPrimaryKey(versionId);

        return INTTRACWSubscriptionRequestChangeEvent.newBuilder()
                .setMessageId(messageId)  // CRITICAL: Set messageId for response correlation
                .addUpserts(visibilitySubscriptionBuilder.build())
                .build();
    }

    private static SubscriptionMessage.Builder buildSubscriptionMessage(CargoVisibilitySubscription subscription) {
        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // Set message type
        messageBuilder.setMessageType(getMessageType(subscription.getState()));
        if (subscription.getType() == null) {
            messageBuilder.setSourceType(SourceType.SOURCE_TYPE_UNSPECIFIED);
        } else {
            messageBuilder.setSourceType(switch (subscription.getType()) {
                case INTTRA -> SourceType.SOURCE_TYPE_INTTRA;
                case CUSTOMER -> SourceType.SOURCE_TYPE_CUSTOMER;
            });
        }

        if (subscription.getClientType() == null) {
            messageBuilder.setClientType(ClientType.CLIENT_TYPE_UNSPECIFIED);
        } else if (subscription.getClientType() == com.inttra.mercury.cargo.visibility.model.ClientType.RESTRICTED) {
            messageBuilder.setClientType(ClientType.CLIENT_TYPE_RESTRICTED);
        } else if (subscription.getClientType() == com.inttra.mercury.cargo.visibility.model.ClientType.UNRESTRICTED) {
            messageBuilder.setClientType(ClientType.CLIENT_TYPE_UNRESTRICTED);
        }

        if (StringUtils.isNotBlank(subscription.getSubscriptionReference())) {
            messageBuilder.setSubscriptionReference(subscription.getSubscriptionReference());
        }

        messageBuilder.setEnableLocationTracking(subscription.isEnableLocationTracking());

        // Set carrier name only if not null
        if (subscription.getCarrierName() != null) {
            messageBuilder.setCarrierName(subscription.getCarrierName());
        }

        // Set carrier code only if not null
        if (subscription.getCarrierScac() != null) {
            messageBuilder.setCarrierCode(subscription.getCarrierScac());
        }

        // Set client reference only if not null
        if (subscription.getHashKey() != null) {
            messageBuilder.setClientReference(subscription.getHashKey());
        }

        // Set transport type
        messageBuilder.setTransportType(TransportType.TRANSPORT_TYPE_SEA);

        // Add booking reference only if carrier booking number is not null
        if (subscription.getCarrierBookingNumber() != null) {
            messageBuilder.addReferences(buildBookingReference(subscription.getCarrierBookingNumber()));
        }

        if (subscription.getReferences() != null) {
            subscription.getReferences().stream()
                    .filter(reference -> reference.getReferenceType() == ReferenceType.BillOfLadingNumber)
                    .forEach(reference -> messageBuilder.addReferences(buildBLReference(reference.getReferenceValue())));
        }

        if (subscription.getServiceType() != null && !subscription.getServiceType().trim().isEmpty()) {
            if (subscription.getServiceType().contains("LCL")) {
                messageBuilder.setContainerMode(ContainerModeType.CONTAINER_MODE_TYPE_LCL);
            } else if (subscription.getServiceType().contains("FCL")) {
                messageBuilder.setContainerMode(ContainerModeType.CONTAINER_MODE_TYPE_FCL);
            } else {
                messageBuilder.setContainerMode(ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED);
            }
        }

        if (StringUtils.isNotBlank(subscription.getOriginUNLOC()) && StringUtils.isNotBlank(subscription.getDestinationUNLOC())) {
            messageBuilder
                    .setOriginUnloc(subscription.getOriginUNLOC())
                    .setDestinationUnloc(subscription.getDestinationUNLOC());
        }
        // Build transport legs
        buildTransportLegs(subscription, messageBuilder);

        return messageBuilder;
    }

    private static MessageType getMessageType(SubscriptionState state) {
        if (state == null) {
            return MessageType.MESSAGE_TYPE_UNSPECIFIED;
        }

        return switch (state) {
            case SUBMITTED -> MessageType.MESSAGE_TYPE_SUBSCRIPTION_REQUESTED;
            case APPROVED -> MessageType.MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED;
            case REJECTED -> MessageType.MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_REJECTED;
            case CANCELLED -> MessageType.MESSAGE_TYPE_SUBSCRIPTION_CANCELLED;
        };
    }

    private static CWReference buildBookingReference(String bookingNumber) {
        CWReference.Builder referenceBuilder = CWReference.newBuilder()
                .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER);

        // Set reference value only if not null
        if (bookingNumber != null) {
            referenceBuilder.setReferenceValue(bookingNumber);
        }

        return referenceBuilder.build();
    }

    private static CWReference buildBLReference(String blNumber) {
        CWReference.Builder referenceBuilder = CWReference.newBuilder()
                .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER);

        // Set reference value only if not null
        if (blNumber != null) {
            referenceBuilder.setReferenceValue(blNumber);
        }

        return referenceBuilder.build();
    }

    static com.e2open.watermill.proto.common.LocalDateTime buildDateTime(LocalDateTime date) {
        if (date == null) {
            return com.e2open.watermill.proto.common.LocalDateTime.getDefaultInstance();
        }

        return com.e2open.watermill.proto.common.LocalDateTime.newBuilder()
                .setDay(date.getDayOfMonth())
                .setMonth(date.getMonthValue())
                .setYear(date.getYear())
                .setHour(date.getHour())
                .setMinute(date.getMinute())
                .setSecond(date.getSecond())
                .build();
    }

    static void buildTransportLegs(CargoVisibilitySubscription subscription, SubscriptionMessage.Builder messageBuilder) {
        if (subscription.getTransportLegs() != null && !subscription.getTransportLegs().isEmpty()) {
            int[] sequenceCounter = {1}; // Using array to allow modification in lambda
            subscription.getTransportLegs().stream()
                    .map(leg -> buildTransportLeg(leg, sequenceCounter[0]++))
                    .forEach(messageBuilder::addTransportLegs);
        }
    }

    private static TransportLeg buildTransportLeg(com.inttra.mercury.cargo.visibility.model.TransportLeg inttraLeg, int autoSequence) {
        TransportLeg.Builder legBuilder = TransportLeg.newBuilder();

        // Set sequence number - use auto-increment if null, empty, or "0"
        String sequenceNumber = inttraLeg.getSequenceNumber();
        if (sequenceNumber == null || sequenceNumber.isEmpty() || "0".equals(sequenceNumber)) {
            legBuilder.setSequence(String.valueOf(autoSequence));
        } else {
            legBuilder.setSequence(sequenceNumber);
        }

        // Set transport mode
        legBuilder.setTransportMode(getTransportMode(inttraLeg.getMode()));

        // Set vessel name only if not null
        if (inttraLeg.getVesselName() != null) {
            legBuilder.setVesselName(inttraLeg.getVesselName());
        }

        // Set voyage number only if not null
        if (inttraLeg.getConveyanceNumber() != null) {
            legBuilder.setVoyageNumber(inttraLeg.getConveyanceNumber());
            legBuilder.setImoNumber(inttraLeg.getConveyanceNumber());
        }

        // Set origin UNLOC only if start location and identifier value are not null
        if (inttraLeg.getStartLocation() != null && inttraLeg.getStartLocation().getIdentifierValue() != null) {
            legBuilder.setOriginUnloc(inttraLeg.getStartLocation().getIdentifierValue());

            // Set estimated departure date if available
            findLocationDate(inttraLeg.getStartLocation().getLocationDates(), LocationDateType.EstimatedDepartureDate)
                    .ifPresent(locationDate -> legBuilder.setEstimatedDepartureDate(buildDateTime(locationDate.getLocalDateTime())));
        }

        // Set destination UNLOC only if end location and identifier value are not null
        if (inttraLeg.getEndLocation() != null && inttraLeg.getEndLocation().getIdentifierValue() != null) {
            legBuilder.setDestinationUnloc(inttraLeg.getEndLocation().getIdentifierValue());

            // Set estimated arrival date if available
            findLocationDate(inttraLeg.getEndLocation().getLocationDates(), LocationDateType.EstimatedArrivalDate)
                    .ifPresent(locationDate -> legBuilder.setEstimatedArrivalDate(buildDateTime(locationDate.getLocalDateTime())));
        }

        return legBuilder.build();
    }

    private static CWTransportMode getTransportMode(com.inttra.mercury.cargo.visibility.model.TransportModeType mode) {
        if (mode == null) {
            return CWTransportMode.CWTRANSPORT_MODE_UNSPECIFIED;
        }

        return switch (mode) {
            case MaritimeTransport -> CWTransportMode.CWTRANSPORT_MODE_SEA;
            case RailTransport, Rail_RoadTransport, Rail_WaterTransport -> CWTransportMode.CWTRANSPORT_MODE_RAIL;
            case RoadTransport, Road_WaterTransport -> CWTransportMode.CWTRANSPORT_MODE_ROAD;
            case InLandWaterTransport, InlandWaterTransport -> CWTransportMode.CWTRANSPORT_MODE_INLAND_WATERWAY;
        };
    }

    private static Optional<LocationDate> findLocationDate(java.util.List<LocationDate> locationDates, LocationDateType type) {
        if (locationDates == null) {
            return Optional.empty();
        }
        return locationDates.stream()
                .filter(locationDate -> locationDate.getType() == type)
                .findFirst();
    }
}
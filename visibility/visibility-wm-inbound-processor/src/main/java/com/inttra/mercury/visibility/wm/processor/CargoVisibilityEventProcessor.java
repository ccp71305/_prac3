package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.TransportLeg;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.Channel;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.visibility.wm.model.InvalidEventCodeException;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class CargoVisibilityEventProcessor implements MessageTypeProcessor {

    public static final String EVENT_CODE_IGNORE = "IGNORE";
    private final ObjectMapper objectMapper;
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;
    private final CargoVisibilitySubscriptionDao subscriptionDao;

    @Inject
    public CargoVisibilityEventProcessor(ObjectMapper objectMapper,
                                         ContainerEventValidator containerEventValidator,
                                         ContainerEventDao containerEventDao,
                                         CargoVisibilitySubscriptionDao subscriptionDao) {
        this.objectMapper = objectMapper;
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.subscriptionDao = subscriptionDao;
    }

    @Override
    public Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception {
        log.info("Processing CargoVisibilityEvent message");
        com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent =
                objectMapper.readValue(payload, com.inttra.mercury.visibility.wm.model.ContainerEvent.class);
        ContainerEventSubmission submission = mapToContainerEventSubmission(wmContainerEvent);
        supplementEventFromSubscription(wmContainerEvent, submission);
        ContainerEvent containerEvent = containerEventValidator.validate(submission);
        Map<String, String> tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        containerEvent.setMetaData(metaData);
        containerEvent = containerEventDao.save(containerEvent);
        tokens.putIfAbsent("containerEventId", containerEvent.getHashKey());
        log.info("Successfully processed CargoVisibilityEvent with containerEventId: {}", containerEvent.getHashKey());
        return tokens;
    }

    private void supplementEventFromSubscription(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        com.inttra.mercury.visibility.wm.model.ContainerEvent.SourceMetaData sourceMetaData =
                wmContainerEvent.getSourceMetaData();
        if (sourceMetaData == null || sourceMetaData.getPrimaryKey() == null
                || sourceMetaData.getPrimaryKey().isEmpty()) {
            log.warn("No primaryKey found in sourceMetaData, skipping recipient population");
            return;
        }
        Optional<CargoVisibilitySubscription> subscription =
                subscriptionDao.findBySubscriptionReference(sourceMetaData.getPrimaryKey());
        populateRecipientsFromSubscription(subscription, submission, sourceMetaData);
        supplementEventLocation(subscription, submission);

    }

    private void supplementEventLocation(Optional<CargoVisibilitySubscription> subscription,
                                         ContainerEventSubmission submission) {
        if (submission.getEventLocation() != null
                && StringUtils.isNotBlank(submission.getEventLocation().getIdentifierValue())) {
            return;
        }
        subscription.ifPresent(sub -> {
            if (trySupplementFromTransportLegs(sub, submission)) {
                return;
            }
            trySupplementFromDestinationUNLOC(sub, submission);
        });
    }

    private boolean trySupplementFromTransportLegs(CargoVisibilitySubscription sub,
                                                   ContainerEventSubmission submission) {
        List<TransportLeg> transportLegs = sub.getTransportLegs();
        if (transportLegs == null || transportLegs.isEmpty()) {
            return false;
        }
        TransportLeg lastLeg = transportLegs.get(transportLegs.size() - 1);
        com.inttra.mercury.cargo.visibility.model.Location endLocation = lastLeg.getEndLocation();
        if (endLocation == null || StringUtils.isBlank(endLocation.getIdentifierValue())) {
            return false;
        }
        Location eventLocation = Location.builder()
                .identifierType(mapSubscriptionLocationIdentifierType(endLocation.getIdentifierType()))
                .identifierValue(endLocation.getIdentifierValue())
                .name(endLocation.getCity())
                .build();
        submission.setEventLocation(eventLocation);
        log.info("Supplemented eventLocation from subscription transport leg endLocation: {}",
                endLocation.getIdentifierValue());
        return true;
    }

    private void trySupplementFromDestinationUNLOC(CargoVisibilitySubscription sub,
                                                   ContainerEventSubmission submission) {
        if (StringUtils.isBlank(sub.getDestinationUNLOC())) {
            return;
        }
        Location eventLocation = Location.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(sub.getDestinationUNLOC())
                .build();
        submission.setEventLocation(eventLocation);
        log.info("Supplemented eventLocation from subscription destinationUNLOC: {}",
                sub.getDestinationUNLOC());
    }

    private LocationIdentifierType mapSubscriptionLocationIdentifierType(
            com.inttra.mercury.cargo.visibility.model.LocationIdentifierType subscriptionType) {
        if (subscriptionType == null) {
            return null;
        }
        switch (subscriptionType) {
            case UNLOC:
                return LocationIdentifierType.UNLOC;
            case PartnerAlias:
                return LocationIdentifierType.Alias;
            default:
                return null;
        }
    }

    private void populateRecipientsFromSubscription(
            Optional<CargoVisibilitySubscription> subscription,
            ContainerEventSubmission submission,
            com.inttra.mercury.visibility.wm.model.ContainerEvent.SourceMetaData sourceMetaData) {
        subscription.ifPresent(sub -> {
            if (sub.getRequestedRecipients() != null && !sub.getRequestedRecipients().isEmpty()) {
                submission.setRecipients(new HashSet<>(sub.getRequestedRecipients()));
                log.info("Populated {} recipient(s) from CargoVisibilitySubscription for primaryKey: {}",
                        sub.getRequestedRecipients().size(), sourceMetaData.getPrimaryKey());
            }
        });
    }

    private ContainerEventSubmission mapToContainerEventSubmission(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent) throws Exception {
        ContainerEventSubmission submission = new ContainerEventSubmission();
        if (StringUtils.isBlank(wmContainerEvent.getEventTypeCode()) ||
                EVENT_CODE_IGNORE.equalsIgnoreCase(wmContainerEvent.getEventTypeCode())) {
            throw new InvalidEventCodeException("Invalid or missing eventTypeCode: "
                    + wmContainerEvent.getEventTypeCode(), wmContainerEvent.getEventTypeCode());
        }
        submission.setCarrierScac(wmContainerEvent.getCarrierScac());
        submission.setEventTypeCode(wmContainerEvent.getEventTypeCode());
        mapEventMetaData(wmContainerEvent, submission);
        mapEventDateTime(wmContainerEvent, submission);
        mapEventLocation(wmContainerEvent, submission);
        mapEquipmentDetails(wmContainerEvent, submission);
        mapReferences(wmContainerEvent, submission);
        mapComments(wmContainerEvent, submission);
        mapProvider(wmContainerEvent, submission);
        return submission;
    }

    private static void mapEventMetaData(com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent, ContainerEventSubmission submission) {
        submission.setChannel(Channel.WATERMILL);
        submission.setCarrierScac(wmContainerEvent.getCarrierScac());
        submission.setProvider(wmContainerEvent.getProvider().getName());
        submission.setPremiumEvent(wmContainerEvent.getTransactionCategoryType() == com.inttra.mercury.visibility.wm.model.ContainerEvent.TransactionCategoryType.TRANSACTION_CATEGORY_TYPE_PREMIUM);
    }

    private void mapEventDateTime(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        if (wmContainerEvent.getLocalEventDateTime() != null) {
            String dateValue = DateFormat.CCYYMMDDHHMMSS.toString(
                    wmContainerEvent.getLocalEventDateTime());
            submission.setEventDateTime(new Date(dateValue, DateFormat.CCYYMMDDHHMMSS));
        }
    }

    private void mapEventLocation(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        com.inttra.mercury.visibility.wm.model.ContainerEvent.EventLocation wmLocation =
                wmContainerEvent.getEventLocation();
        if (wmLocation == null) {
            return;
        }
        submission.setEventLocation(Location.builder()
                .identifierType(mapLocationIdentifierType(wmLocation.getIdentifierType()))
                .identifierValue(wmLocation.getIdentifierValue())
                .name(wmLocation.getName())
                .build());
    }

    private void mapEquipmentDetails(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        com.inttra.mercury.visibility.wm.model.ContainerEvent.EquipmentDetails wmEquip =
                wmContainerEvent.getEquipmentDetails();
        if (wmEquip == null) {
            return;
        }
        submission.setEquipmentDetails(EquipmentDetail.builder()
                .equipmentReference(wmEquip.getEquipmentReference())
                .equipmentSizeTypeCode(wmEquip.getEquipmentSizeTypeCode())
                .emptyIndicatorCode(mapEmptyIndicatorCode(wmEquip.getEmptyIndicatorCode()))
                .build());
    }

    private void mapReferences(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        if (wmContainerEvent.getReferences() == null || wmContainerEvent.getReferences().isEmpty()) {
            return;
        }
        Set<Reference> references = wmContainerEvent.getReferences().stream()
                .map(ref -> Reference.builder()
                        .referenceType(mapReferenceType(ref.getReferenceType()))
                        .referenceValue(ref.getReferenceValue())
                        .build())
                .filter(ref -> ref.getReferenceType() != null)
                .collect(Collectors.toSet());
        submission.setReferences(references);
    }

    private void mapComments(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        submission.setComments(wmContainerEvent.getComments());
    }


    private void mapProvider(
            com.inttra.mercury.visibility.wm.model.ContainerEvent wmContainerEvent,
            ContainerEventSubmission submission) {
        if (wmContainerEvent.getProvider() != null) {
            submission.setProvider(wmContainerEvent.getProvider().getName());
        }
    }

    private LocationIdentifierType mapLocationIdentifierType(
            com.inttra.mercury.visibility.wm.model.ContainerEvent.LocationIdentifierType wmType) {
        if (wmType == null) {
            return null;
        }
        switch (wmType) {
            case LOCATION_IDENTIFIER_TYPE_UNLOC:
                return LocationIdentifierType.UNLOC;
            case LOCATION_IDENTIFIER_TYPE_UNLOC_OR_ALIAS:
                return LocationIdentifierType.UnlocOrAlias;
            default:
                return null;
        }
    }

    private ReferenceType mapReferenceType(
            com.inttra.mercury.visibility.wm.model.ContainerEvent.ReferenceType wmType) {
        if (wmType == null) {
            return null;
        }
        switch (wmType) {
            case REFERENCE_TYPE_CARRIER_BOOKING_NUMBER:
                return ReferenceType.CarrierBookingReference;
            case REFERENCE_TYPE_BILL_OF_LADING_NUMBER:
                return ReferenceType.BillOfLadingNumber;
            default:
                return null;
        }
    }

    private EmptyIndicatorCode mapEmptyIndicatorCode(
            com.inttra.mercury.visibility.wm.model.ContainerEvent.EmptyIndicatorCode wmCode) {
        if (wmCode == null) {
            return null;
        }
        switch (wmCode) {
            case EMPTY_INDICATOR_CODE_EMPTY:
                return EmptyIndicatorCode.Empty;
            case EMPTY_INDICATOR_CODE_LADEN:
                return EmptyIndicatorCode.Laden;
            default:
                return null;
        }
    }

    @Override
    public WatermillMessageType getMessageType() {
        return WatermillMessageType.CARGO_VISIBILITY_EVENT;
    }
}
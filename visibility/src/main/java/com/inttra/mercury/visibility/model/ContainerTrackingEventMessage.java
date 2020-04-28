package com.inttra.mercury.visibility.model;

import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransactionIdentifierTypeValues;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class ContainerTrackingEventMessage implements Comparable<ContainerTrackingEventMessage> {
    // TODO: remove
    private long txSetHdrNumber;
    private String carrierScac;
    private String zip;

    private String statusCode;
    private Date statusDate;
    private String statusLocationCode;
    private String equipmentId;
    private String equipmentTypeId;
    private String sealNumber;
    private String carrierReferenceNumber;
    private String vesselName;
    private String conveyanceNumber;
    private String fullEmptyIndicatorCode;
    private Geography statusLocation;
    private ContainerType equipmentType;
    private String fullEmptyIndicatorDescription;
    private String statusDescription;
    private String inttraReferenceNumber;
    private String carrierId;
    private String billOfLading;
    private String bookingNumber;



    public ContainerTrackingEventMessage(ContainerTrackingEvent containerTrackingEvent) {
        ObjectPopulator objectPopulator = new ObjectPopulator();
        objectPopulator.populateFieldsFrom(containerTrackingEvent);
    }

    @Override
    public int compareTo(ContainerTrackingEventMessage other) {
        if (statusDate == null || other == null || other.statusDate == null) {
            throw new IllegalStateException("Missing required fields for comparison: " + statusDate + " " + other + " " + other.statusDate);
        }
        return statusDate.getLocalDateTime().compareTo(other.statusDate.getLocalDateTime());
    }

    private class ObjectPopulator {

        public void populateFieldsFrom(ContainerTrackingEvent containerTrackingEvent) {
            carrierId = containerTrackingEvent.getCarrierId();

            ExportSEPartInt messagePayload = containerTrackingEvent.getMessage();
            ExportSEPartInt.Transactions transactions = messagePayload.getTransactions();
            ExportPISETransactionType exportPISETransactionType = transactions.getTransaction();
            PISETransactionContentType piseTransactionContentType = exportPISETransactionType.getContent();
            PISETransactionDetailsType piseTransactionDetailsType = piseTransactionContentType.getDetails();
            PISETransactionPropertiesType piseTransactionPropertiesType = piseTransactionContentType.getProperties();

            if (piseTransactionPropertiesType != null) {
                PISETransLocType piseTransLocType = piseTransactionPropertiesType.getTransport();
                populateCarriageData(piseTransLocType);
                populateReferenceNumber(piseTransactionPropertiesType);
            }
            if (piseTransactionDetailsType != null) {
                equipmentId = piseTransactionDetailsType.getEquipmentIdentifier();
                equipmentTypeId = piseTransactionDetailsType.getEquipmentSizeType().getCode().getValue();
                populateFullEmptyIndicatorCode(piseTransactionDetailsType);
                populateEventDetails(piseTransactionDetailsType);
            }
        }

        private void populateEventDetails(PISETransactionDetailsType piseTransactionDetailsType) {
            PIEventDetailsType piEventDetailsType = piseTransactionDetailsType.getEventDetails();
            PIEventType piEventType = piEventDetailsType.getEventType();
            if (piEventType != null) {
                statusCode = piEventType.getEventCode().getValue();
                statusDescription = piEventType.getDescription();
            }
            statusLocationCode = piEventDetailsType.getEventLocation().getLocationIdentifier().getValue();
            populateEventDate(piEventDetailsType);
            PIEventDetailsType.EventReferences eventReferences = piEventDetailsType.getEventReferences();
            if (eventReferences != null) {
                List<PIEventReferenceType> piEventReferenceTypes = eventReferences.getReference();
                if (piEventReferenceTypes != null) {
                    for (PIEventReferenceType piEventReferenceType : piEventReferenceTypes) {
                        if (PIEventReferenceTypeValues.BILL_OF_LADING_NUMBER == piEventReferenceType.getType()) {
                            billOfLading = piEventReferenceType.getValue();
                        } else if (PIEventReferenceTypeValues.BOOKING_NUMBER == piEventReferenceType.getType()) {
                            bookingNumber = piEventReferenceType.getValue();
                        }
                    }
                }
            }
        }

        private void populateCarriageData(PISETransLocType piseTransLocType) {
            if (piseTransLocType != null) {
                TransLocCarriageType transLocCarriageType = piseTransLocType.getCarriage();
                if (transLocCarriageType != null) {
                    TransLocVesselType transLocVesselType = transLocCarriageType.getVessel();
                    if (transLocVesselType != null) {
                        vesselName = transLocVesselType.getVesselName();
                    }
                    conveyanceNumber = transLocCarriageType.getConveyanceNumber();
                }
            }
        }

        private void populateFullEmptyIndicatorCode(PISETransactionDetailsType piseTransactionDetailsType) {
            if (piseTransactionDetailsType.getFullIndicator() != null) {
                if (IndicatorTypeValues.TRUE == piseTransactionDetailsType.getFullIndicator()) {
                    fullEmptyIndicatorCode = FullEmptyIndicatorCode.L.name();
                } else if (IndicatorTypeValues.FALSE == piseTransactionDetailsType.getFullIndicator()) {
                    fullEmptyIndicatorCode = FullEmptyIndicatorCode.E.name();
                }
            }
        }

        private void populateEventDate(PIEventDetailsType piEventDetailsType) {
            List<PIEventDateType> piEventDateTypes = piEventDetailsType.getEventDate();
            for (PIEventDateType piEventDateType : piEventDateTypes) {
                if (PIEventDateTypeValues.EVENT_DATE == piEventDateType.getType()) {
                    DateFormat dateFormat = DateFormat.valueOf(piEventDateType.getFormat().value());
                    LocalDateTime localDateTime = dateFormat.toLocalDateTime(piEventDateType.getValue());
                    statusDate = new Date(localDateTime);
                }
            }
        }

        private void populateReferenceNumber(PISETransactionPropertiesType piseTransactionPropertiesType) {
            PIMatchedCoreTransactionsType piMatchedCoreTransactionsType = piseTransactionPropertiesType.getMatchedCoreTransactions();
            if (piMatchedCoreTransactionsType != null) {
                List<PIMatchedCoreTransactionType> piMatchedCoreTransactionTypes = piMatchedCoreTransactionsType.getTransaction();
                if (piMatchedCoreTransactionTypes != null) {
                    for (PIMatchedCoreTransactionType piMatchedCoreTransactionType : piMatchedCoreTransactionTypes) {
                        PIMatchedTransactionIdentifiersType piMatchedTransactionIdentifiersType = piMatchedCoreTransactionType.getIdentifiers();
                        if (TransactionIdentifierTypeValues.CARRIER_BOOKING_NUMBER == piMatchedTransactionIdentifiersType.getType().value()) {
                            carrierReferenceNumber = piMatchedTransactionIdentifiersType.getValue();
                        } else if (TransactionIdentifierTypeValues.INTTRA_REFERENCE == piMatchedTransactionIdentifiersType.getType().value()) {
                            inttraReferenceNumber = piMatchedTransactionIdentifiersType.getValue();
                        }
                    }
                }
            }
        }
    }
}

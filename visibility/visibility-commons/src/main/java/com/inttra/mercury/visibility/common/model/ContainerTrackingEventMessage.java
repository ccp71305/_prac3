package com.inttra.mercury.visibility.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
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
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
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
@Deprecated
public class ContainerTrackingEventMessage implements Comparable<ContainerTrackingEventMessage> {
    private String carrierScac;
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

    @JsonIgnore
    private LocalDateTime transactionDate;

    public ContainerTrackingEventMessage(ContainerTrackingEvent containerTrackingEvent) {
        ObjectPopulator objectPopulator = new ObjectPopulator();
        objectPopulator.populateFieldsFrom(containerTrackingEvent);
    }

    @Override
    public int compareTo(ContainerTrackingEventMessage other) {
        if (statusDate == null || other == null || other.statusDate == null) {
            throw new IllegalStateException("Missing required fields for comparison: " + statusDate + " " + other + " " + other.statusDate);
        }
        return statusDate.getDateValue().compareTo(other.statusDate.getDateValue());
    }

    private class ObjectPopulator {

        public void populateFieldsFrom(ContainerTrackingEvent containerTrackingEvent) {
            carrierId = containerTrackingEvent.getCarrierId();
            inttraReferenceNumber = containerTrackingEvent.getBkInttraReferenceNumber() != null ? containerTrackingEvent.getBkInttraReferenceNumber() : containerTrackingEvent.getSiInttraReferenceNumber();
            bookingNumber = containerTrackingEvent.getBookingNumber();
            billOfLading = containerTrackingEvent.getBillOfLading();

            ExportSEPartInt messagePayload = containerTrackingEvent.getMessage();
            ExportCoreHeaderType header = messagePayload.getHeader();
            if (header != null) {
                populateTransactionDate(header);
            }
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

        private void populateTransactionDate(ExportCoreHeaderType header) {
            if (header.getDateTimeStamp() == null) {
                transactionDate = LocalDateTime.now();
            } else {
                transactionDate = header.getDateTimeStamp().toGregorianCalendar().toZonedDateTime().toLocalDateTime();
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
                    statusDate = new Date(piEventDateType.getValue(), dateFormat);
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
                        }
                    }
                }
            }
        }
    }
}

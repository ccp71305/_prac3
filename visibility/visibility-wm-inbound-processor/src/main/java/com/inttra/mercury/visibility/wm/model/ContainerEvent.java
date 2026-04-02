package com.inttra.mercury.visibility.wm.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Java model representation of the ContainerEvent protobuf message.
 * This class provides a simple POJO for working with container event data.
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContainerEvent {
    private ZonedDateTime transmissionDateTime;
    private String version;
    private Provider provider;
    private String carrierScac;
    private String eventTypeCode;
    private String eventTypeDescription;
    private boolean estimatedIndicator;
    private ZonedDateTime eventDateTime;
    private EventLocation eventLocation;
    private EquipmentDetails equipmentDetails;
    @Builder.Default
    private List<Reference> references = new ArrayList<>();
    @Builder.Default
    private List<String> recipients = new ArrayList<>();
    private TransportationDetails transportationDetails;
    @Builder.Default
    private List<String> comments = new ArrayList<>();
    @Builder.Default
    private List<Property> optionalProperties = new ArrayList<>();
    private TransactionCategoryType transactionCategoryType;
    private SourceMetaData sourceMetaData;
    private LocalDateTime localEventDateTime;
    private String primaryKey;
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Provider {
        private ProviderType type;
        private String idType;
        private String id;
        private String name;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Property {
        private String key;
        @Builder.Default
        private List<String> value = new ArrayList<>();
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EventLocation {
        private LocationIdentifierType identifierType;
        private String identifierValue;
        private String name;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EquipmentDetails {
        private String equipmentReference;
        private String equipmentSizeTypeCode;
        private EmptyIndicatorCode emptyIndicatorCode;
        @Builder.Default
        private List<String> sealNumbers = new ArrayList<>();
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Reference {
        private ReferenceType referenceType;
        private String referenceValue;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TransportationDetails {
        private VesselDetails vesselDetails;
        private String voyageNumber;
        @Builder.Default
        private List<TransportationLocation> transportationLocations = new ArrayList<>();
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VesselDetails {
        private String vesselName;
        private String imoNumber;
        private String mmsiNumber;
        private String vesselOperator;
        private String vesselCountryFlag;
        private GeoCoordinate lastKnownCoordinates;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeoCoordinate {
        private Double latitude;
        private Double longitude;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TransportationLocation {
        private LocationIdentifierType identifierType;
        private String identifierValue;
        private String name;
        private LocationType locationType;
        @Builder.Default
        private List<TransportationDate> transportationDates = new ArrayList<>();
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TransportationDate {
        private TransportationDateType dateType;
        private ZonedDateTime dateTime;
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SourceMetaData {
        private String topic;
        private String offset;
        private String primaryKey;
        private String version;
        private byte[] originalMessage;
        @Builder.Default
        private List<ErrorDetail> errorDetail = new ArrayList<>();
    }
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ErrorDetail {
        private String code;
        private String message;
    }
    // Enums
    public enum ProviderType {
        PROVIDER_TYPE_UNSPECIFIED,
        PROVIDER_TYPE_CARRIER,
        PROVIDER_TYPE_LOGISTIC_VISIBILITY_VENDOR
    }
    public enum TransactionCategoryType {
        TRANSACTION_CATEGORY_TYPE_UNSPECIFIED,
        TRANSACTION_CATEGORY_TYPE_PREMIUM,
        TRANSACTION_CATEGORY_TYPE_NON_PREMIUM
    }
    public enum EmptyIndicatorCode {
        EMPTY_INDICATOR_CODE_UNSPECIFIED,
        EMPTY_INDICATOR_CODE_EMPTY,
        EMPTY_INDICATOR_CODE_LADEN
    }
    public enum ReferenceType {
        REFERENCE_TYPE_UNSPECIFIED,
        REFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
        REFERENCE_TYPE_BILL_OF_LADING_NUMBER
    }
    public enum LocationType {
        LOCATION_TYPE_UNSPECIFIED,
        LOCATION_TYPE_PORT_OF_LOAD,
        LOCATION_TYPE_PLACE_OF_RECEIPT,
        LOCATION_TYPE_PORT_OF_DISCHARGE,
        LOCATION_TYPE_PLACE_OF_DELIVERY,
        LOCATION_TYPE_TRANSSHIPMENT_LOCATION
    }
    public enum LocationIdentifierType {
        LOCATION_IDENTIFIER_TYPE_UNSPECIFIED,
        LOCATION_IDENTIFIER_TYPE_UNLOC,
        LOCATION_IDENTIFIER_TYPE_UNLOC_OR_ALIAS
    }
    public enum TransportationDateType {
        TRANSPORTATION_DATE_TYPE_UNSPECIFIED,
        TRANSPORTATION_DATE_TYPE_ESTIMATED_ARRIVAL_DATE,
        TRANSPORTATION_DATE_TYPE_ACTUAL_ARRIVAL_DATE,
        TRANSPORTATION_DATE_TYPE_ESTIMATED_DEPARTURE_DATE,
        TRANSPORTATION_DATE_TYPE_ACTUAL_DEPARTURE_DATE
    }
}

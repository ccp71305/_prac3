package com.inttra.mercury.bl.service.shippinginstruction.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.inttra.mercury.bl.service.shippinginstruction.model.ReferenceType.BookingNumber;
import static com.inttra.mercury.bl.service.shippinginstruction.model.ReferenceType.FreightForwarderRefNumber;
import static com.inttra.mercury.bl.service.shippinginstruction.model.ReferenceType.ShipperReferenceNumber;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SIDetailForBillOfLading {
    private long searchId;
    private long originalSiId;
    private long siId;
    private String shipmentId;
    private boolean webTransaction;
    private List<Reference> references;
    private List<Location> locations;

    @JsonIgnore
    public List<String> getShipperReferenceNumbers() {
        return getReferenceNumbers(ShipperReferenceNumber);
    }

    @JsonIgnore
    public List<String> getFreightForwarderRefNumbers() {
        return getReferenceNumbers(FreightForwarderRefNumber);
    }

    @JsonIgnore
    public List<String> getCarrierBookingRefNumbers() {
        return getReferenceNumbers(BookingNumber);
    }

    @JsonIgnore
    public List<Location> getPlaceOfDelivery() {
        return getLocations(LocationType.PlaceOfDelivery);
    }

    @JsonIgnore
    public List<Location> getPlaceOfReceipt() {
        return getLocations(LocationType.PlaceOfReceipt);
    }

    @JsonIgnore
    public List<Location> getPortOfDischarge() {
        return getLocations(LocationType.PortOfDischarge);
    }

    @JsonIgnore
    public List<Location> getPortOfLoad() {
        return getLocations(LocationType.PortOfLoad);
    }

    @JsonIgnore
    public Location getOrigin() {
        return getPlaceOfReceipt().stream().findFirst().orElse(getPortOfLoad().stream().findFirst().orElse(null));
    }

    @JsonIgnore
    public Location getDestination() {
        return getPlaceOfDelivery().stream().findFirst().orElse(getPortOfDischarge().stream().findFirst().orElse(null));
    }

    private List<String> getReferenceNumbers(ReferenceType type) {
        if(references != null && !references.isEmpty()) {
            return references.stream().filter(Objects::nonNull)
                    .filter(ref -> type.name().equalsIgnoreCase(ref.getReferenceType()))
                    .map(Reference::getReferenceValue)
                    .filter(str -> !Strings.isNullOrEmpty(str))
                    .toList();
        }
        return Collections.emptyList();
    }

    private List<Location> getLocations(LocationType type) {
        if(locations != null && !locations.isEmpty()) {
            return locations.stream().filter(Objects::nonNull)
                    .filter(ref -> type.name().equalsIgnoreCase(ref.getLocationType()))
                    .toList();
        }
        return Collections.emptyList();
    }

    public String getShipmentId() {
        return !this.webTransaction ? this.shipmentId : null;
    }
}

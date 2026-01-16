package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WatermillBookingDetail {
    @JsonProperty
    @Valid
    private String state;
    @JsonProperty
    @Valid
    private EnrichedAttributes enrichedAttributes;
    @JsonProperty
    @Valid
    private BookingContract payload;
    @JsonProperty
    private String carrierScac;

    public Optional<String> getBookingNumber() {
        return Optional.ofNullable(payload)
                .flatMap(p -> Optional.ofNullable(p.getReferences()))
                .flatMap(refs -> refs.stream()
                        .filter(ref -> ref.getReferenceType() == ReferenceType.BookingNumber)
                        .map(Reference::getReferenceValue)
                        .findFirst());
    }

    public Set<String> getBookingParties() {
        if (enrichedAttributes == null || enrichedAttributes.getMultiVersionAttributes() == null) {
            return new HashSet<>();
        }
        return enrichedAttributes.getMultiVersionAttributes().getPartyMap().values().stream()
                .filter(parties -> parties != null && !parties.isEmpty())
                .flatMap(Collection::stream)
                .map(TransactionParty::getPartyINTTRACompanyId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public TransactionParty getCarrierParty() {
        if (enrichedAttributes == null || enrichedAttributes.getMultiVersionAttributes() == null) {
            return null;
        }
        return enrichedAttributes.getMultiVersionAttributes().getPartyMap().entrySet().stream()
                .filter(entry -> "carrier".equalsIgnoreCase(entry.getKey()))
                .filter(entry -> entry.getValue() != null && !entry.getValue().isEmpty())
                .map(entry -> entry.getValue().get(0))
                .findFirst()
                .orElse(null);
    }
}

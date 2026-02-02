package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Model class representing the connection/mapping between a Carrier Network
 * Participant and an eBL Provider.
 * This class maps to the Carrier_EBLProvider_Connection database table and
 * establishes
 * the many-to-many relationship between carriers and their supported eBL
 * providers.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierEblProviderConnection extends ComparableObject<CarrierEblProviderConnection> {

    /**
     * Unique identifier for the carrier-provider connection
     */
    private Long id;

    /**
     * Network Participant ID of the carrier
     * References NetworkParticipant.id
     */
    @NotNull(message = "Carrier Network Participant ID cannot be null")
    @Positive(message = "Carrier Network Participant ID must be positive")
    @CompareField(displayName = "Carrier Network Participant")
    private Long carrierNetworkParticipantId;

    /**
     * eBL Provider ID
     * References EBLProvider.id
     */
    @NotNull(message = "EBL Provider ID cannot be null")
    @Positive(message = "EBL Provider ID must be positive")
    @CompareField(displayName = "eBL Provider")
    private Long eblProviderId;


    /**
     * Preferred EBL Provider Code Type ID
     * References EBLProviderCodeType.id
     */
    @NotNull(message = "Preferred EBL Provider Code Type ID cannot be null")
    @Positive(message = "Preferred EBL Provider Code Type ID must be positive")
    @CompareField(displayName = "Preferred EBL Provider Code Type")
    private Long preferredEBLProviderCodeId;

    /**
     * Indicates if this carrier-provider connection is currently active
     */
    @CompareField(displayName = "Active")
    private Boolean active;

    /**
     * Timestamp when the connection was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Date created;

    /**
     * Timestamp when the connection was last modified
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Date lastModified;

    @Override
    public String toString() {
        return String.format(
                "id: %s, carrierNetworkParticipantId: %s, eblProviderId: %s, preferredEBLProviderCodeId: %s, active: %s",
                this.id == null ? "" : this.id.toString(),
                this.carrierNetworkParticipantId == null ? "" : this.carrierNetworkParticipantId.toString(),
                this.eblProviderId == null ? "" : this.eblProviderId.toString(),
                this.preferredEBLProviderCodeId == null ? "" : this.preferredEBLProviderCodeId.toString(),
                this.active == null ? "" : this.active.toString()
        );
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal,
            CarrierEblProviderConnection objectToCompare) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    public List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal, CarrierEblProviderConnection previousObject,
            CarrierEblProviderConnection newObject) {
        List<Field> diffList = compare(previousObject, newObject, CarrierEblProviderConnection.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getId() : newObject.getId());
        if (!diffList.isEmpty()) {
            return Collections.singletonList(AuditTrail.builder()
                    .type(CarrierEblProviderConnection.class)
                    .displayName("Carrier eBL Provider Connection")
                    .entityId(entityId)
                    .attributeName("Carrier eBL Provider Connection")
                    .previousValue(previousObject == null ? "" : previousObject.toString())
                    .newValue(newObject == null ? "" : newObject.toString())
                    .createdById(String.valueOf(inttraPrincipal.getId()))
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(previousObject == null ? new CarrierEblProviderConnection() : previousObject)
                    .build());
        } else {
            return Collections.emptyList();
        }
    }

}
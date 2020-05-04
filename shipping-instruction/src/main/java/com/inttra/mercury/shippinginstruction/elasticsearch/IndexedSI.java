package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import com.inttra.mercury.shippinginstruction.util.Json;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
public class IndexedSI implements Record {

    private java.util.Date expiresOn;

    private Set<String> companiesWithAccess;

    private String lastModifiedDateUtc;

    private String state;

    private String requestorName;

    private String requestorId;

    private String shipperName;

    private String forwarderName;

    private String consigneeName;

    private String contractPartyName;

    private String carrierName;

    private String inttraReferenceNumber;

    private String siId;

    private String siName;

    private List<String> carrierBookingNumbers;

    private List<String> shipperReferenceNumbers;

    private List<String> forwarderReferenceNumbers;

    private List<String> blReferenceNumbers;

    private String carrierIdAndName;

    private String carrierScac;

    private String carrierId;

    private String createdBy;

    private String createdByAndFullName;

    private String mainCarriageVesselName;

    private String mainCarriageConveyanceNumber;

    private String shipmentId;

    private String lastModifiedBy;

    public void addCarrierBookingNumbers(String carrierBookingNumber) {
        if (this.carrierBookingNumbers == null) {
            this.carrierBookingNumbers = new ArrayList<>();
        }
        this.carrierBookingNumbers.add(carrierBookingNumber);
    }

    public void addBlReferenceNumbers(String blReferenceNumber) {
        if (this.blReferenceNumbers == null) {
            this.blReferenceNumbers = new ArrayList<>();
        }
        this.blReferenceNumbers.add(blReferenceNumber);
    }

    public void addForwarderReferenceNumbers(String forwarderReferenceNumber) {
        if (this.forwarderReferenceNumbers == null) {
            this.forwarderReferenceNumbers = new ArrayList<>();
        }
        this.forwarderReferenceNumbers.add(forwarderReferenceNumber);
    }

    public void addShipperReferenceNumbers(String shipperReferenceNumber) {
        if (this.shipperReferenceNumbers == null) {
            this.shipperReferenceNumbers = new ArrayList<>();
        }
        this.shipperReferenceNumbers.add(shipperReferenceNumber);
    }


    private void setReference(List<SIReference> references) {
        for (SIReference SIReference : references) {
            if (SIReference.getReferenceType() == SIReferenceType.BillOfLadingNumber) {
                addBlReferenceNumbers(SIReference.getReferenceValue());
            } else if (SIReference.getReferenceType() == SIReferenceType.FreightForwarderRefNumber) {
                addForwarderReferenceNumbers(SIReference.getReferenceValue());
            } else if (SIReference.getReferenceType() == SIReferenceType.ShipmentID) {
                setShipmentId(SIReference.getReferenceValue());
            } else if (SIReference.getReferenceType() == SIReferenceType.ShipperReferenceNumber) {
                addShipperReferenceNumbers(SIReference.getReferenceValue());
            } else if (SIReference.getReferenceType() == SIReferenceType.BookingNumber) {
                addCarrierBookingNumbers(SIReference.getReferenceValue());
            }
        }
    }

    private void setCarrier(TransactionParty party) {
        if (ElasticsearchSupport.CARRIER_PARTY_TYPE.equals(party.getPartyRole())) {
            setCarrierName(party.getPartyName());
            setCarrierScac(party.getPartyScac());
            setCarrierId(party.getPartyINTTRACompanyId());
        }
    }

    private void setRequestor(TransactionParty party) {
        if (ElasticsearchSupport.REQUESTOR_PARTY_TYPE.equals(party.getPartyRole())) {
            setRequestorName(party.getPartyName());
            setRequestorId(party.getPartyINTTRACompanyId());
        }
    }

    private void setConsignee(TransactionParty party) {
        if (ElasticsearchSupport.CONSIGNEE_PARTY_TYPE.equals(party.getPartyRole()))
            setConsigneeName(party.getPartyName());
    }

    private void setForwarder(TransactionParty party) {
        if (ElasticsearchSupport.FORWARD_PARTY_TYPE.equals(party.getPartyRole()))
            setForwarderName(party.getPartyName());
    }

    private void setShipper(TransactionParty party) {
        if (ElasticsearchSupport.SHIPPER_PARTY_TYPE.equals(party.getPartyRole()))
            setShipperName(party.getPartyName());
    }

    private void setContractParty(TransactionParty party) {
        if (ElasticsearchSupport.CONTRACT_PARTY_TYPE.equals(party.getPartyRole()))
            setContractPartyName(party.getPartyName());
    }

    private void setParties(List<TransactionParty> parties) {
        for (TransactionParty party : parties) {
            setCarrier(party);
            setConsignee(party);
            setForwarder(party);
            setRequestor(party);
            setShipper(party);
            setContractParty(party);
        }
    }

    public IndexedSI(SIContract contract, String siId) {
        setSiId(siId);
        setState(contract.getSiStateType().name());
        setInttraReferenceNumber(contract.getInttraReference());
        setReference(contract.getReferences());
        setParties(contract.getParties());
        setMainCarriageConveyanceNumber(contract.getTransport().getCarriage().getConveyanceNumber());
        setMainCarriageVesselName(contract.getTransport().getCarriage().getVesselName());
        setLastModifiedBy("System");
        setLastModifiedDateUtc(contract.getMessageDatetime().getLocalDateTime().format(DateTimeFormatter.ofPattern(ElasticsearchSupport.DATE_FORMAT)));
        log.info("Indexed Data -> " + Json.toJsonString(this));
    }

    @Override
    public String getId() {
        return getInttraReferenceNumber();
    }
}

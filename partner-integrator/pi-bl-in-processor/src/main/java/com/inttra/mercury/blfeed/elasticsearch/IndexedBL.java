package com.inttra.mercury.blfeed.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.Reference;
import com.inttra.mercury.blfeed.model.TransactionParty;
import com.inttra.mercury.blfeed.model.types.ReferenceType;
import com.inttra.mercury.blfeed.util.Json;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
public class IndexedBL implements Record {

    private java.util.Date expiresOn;

    private Set<String> companiesWithAccess;

    private String lastModifiedDateUtc;

    private String state;

    private String requestorName;

    private String requestorId;

    private String shipperName;

    private String shipperId;

    private String forwarderName;

    private String forwarderId;

    private String consigneeName;

    private String consigneeId;

    private String contractPartyName;

    private String contractPartyId;

    private String freightPayerName;

    private String freightPayerId;

    private String mainNotifyPartyName;

    private String mainNotifyPartyId;

    private String billOfLadingRecipientName;

    private String billOfLadingRecipientId;

    private String exporterName;

    private String exporterId;

    private String goodsOwnerName;

    private String goodsOwnerId;

    private String toOrderName;

    private String toOrderId;

    private String carrierName;

    private String inttraReferenceNumber;

    private String siId;

    private String siName;

    private List<String> purchaseOrderNumbers;

    private List<String> carrierBookingNumbers;

    private List<String> shipperReferenceNumbers;

    private List<String> forwarderReferenceNumbers;

    private List<String> blReferenceNumbers;

    private List<String> consigneeOrderReferenceNumbers;

    private List<String> contractReferenceNumbers;

    private List<String> transactionReferenceNumbers;

    private List<String> exportReferenceNumbers;

    private List<String> exportLicenseReferenceNumbers;

    private List<String> inttraSINumbers;

    private List<String> letterOfCreditNumbers;

    private List<String> brokerReferenceNumbers;

    private List<String> govtReferenceNumbers;

    private List<String> houseBillOfLadingNumbers;

    private List<String> vehicleIdentificationNumbers;

    private List<String> tariffNumbers;

    private List<String> invoiceNumbers;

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

    private void setReference(List<Reference> references) {
        for (Reference blReference : references) {
            if (blReference.getReferenceType() == ReferenceType.BillOfLadingNumber) {
                addBlReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.FreightForwarderRefNumber) {
                addForwarderReferenceNumbers(blReference.getReferenceValue());
           // } else if (blReference.getReferenceType() == ReferenceType.ShipmentID) {
            //    setShipmentId(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.ShipperReferenceNumber) {
                addShipperReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.BookingNumber) {
                addCarrierBookingNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.PurchaseOrderNumber) {
                addPurchaseOrderNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.ConsigneeOrderNumber) {
                addConsigneeOrderNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.ContractNumber) {
                addContractNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.TransactionReferenceNumber) {
                addTransactionReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.ExporterReferenceNumber) {
                addExporterReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.ExporterLicenseNumber) {
                addExporterLicenseNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.INTTRASINumber) {
                addINTTRASINumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.LetterOfCreditNumber) {
                addLetterOfCreditNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.BrokerReferenceNumber) {
                addBrokerReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.GovtReferenceNumber) {
                addGovtReferenceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.InvoiceNumber) {
                addInvoiceNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.HouseBillOfLadingNumber) {
                addHouseBillOfLadingNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.VehicleIdentificationNumber) {
                addVehicleIdentificationNumbers(blReference.getReferenceValue());
            } else if (blReference.getReferenceType() == ReferenceType.TariffNumber) {
                addTariffNumbers(blReference.getReferenceValue());
            }
        }
    }

    public void addLetterOfCreditNumbers(String blReferenceNumber) {
        if (this.letterOfCreditNumbers == null) {
            this.letterOfCreditNumbers = new ArrayList<>();
        }
        this.letterOfCreditNumbers.add(blReferenceNumber);
    }

    public void addINTTRASINumbers(String blReferenceNumber) {
        if (this.inttraSINumbers == null) {
            this.inttraSINumbers = new ArrayList<>();
        }
        this.inttraSINumbers.add(blReferenceNumber);
    }

    public void addExporterLicenseNumbers(String blReferenceNumber) {
        if (this.exportLicenseReferenceNumbers == null) {
            this.exportLicenseReferenceNumbers = new ArrayList<>();
        }
        this.exportLicenseReferenceNumbers.add(blReferenceNumber);
    }


    public void addExporterReferenceNumbers(String blReferenceNumber) {
        if (this.exportReferenceNumbers == null) {
            this.exportReferenceNumbers = new ArrayList<>();
        }
        this.exportReferenceNumbers.add(blReferenceNumber);
    }


    public void addTransactionReferenceNumbers(String blReferenceNumber) {
        if (this.transactionReferenceNumbers == null) {
            this.transactionReferenceNumbers = new ArrayList<>();
        }
        this.transactionReferenceNumbers.add(blReferenceNumber);
    }

    public void addContractNumbers(String blReferenceNumber) {
        if (this.contractReferenceNumbers == null) {
            this.contractReferenceNumbers = new ArrayList<>();
        }
        this.contractReferenceNumbers.add(blReferenceNumber);
    }

    public void addPurchaseOrderNumbers(String blReferenceNumber) {
        if (this.purchaseOrderNumbers == null) {
            this.purchaseOrderNumbers = new ArrayList<>();
        }
        this.purchaseOrderNumbers.add(blReferenceNumber);
    }


    public void addConsigneeOrderNumbers(String blReferenceNumber) {
        if (this.consigneeOrderReferenceNumbers == null) {
            this.consigneeOrderReferenceNumbers = new ArrayList<>();
        }
        this.consigneeOrderReferenceNumbers.add(blReferenceNumber);
    }

    public void addBrokerReferenceNumbers(String blReferenceNumber) {
        if (this.brokerReferenceNumbers == null) {
            this.brokerReferenceNumbers = new ArrayList<>();
        }
        this.brokerReferenceNumbers.add(blReferenceNumber);
    }

    public void addGovtReferenceNumbers(String blReferenceNumber) {
        if (this.govtReferenceNumbers == null) {
            this.govtReferenceNumbers = new ArrayList<>();
        }
        this.govtReferenceNumbers.add(blReferenceNumber);
    }

    public void addHouseBillOfLadingNumbers(String blReferenceNumber) {
        if (this.houseBillOfLadingNumbers == null) {
            this.houseBillOfLadingNumbers = new ArrayList<>();
        }
        this.houseBillOfLadingNumbers.add(blReferenceNumber);
    }

    public void addVehicleIdentificationNumbers(String blReferenceNumber) {
        if (this.vehicleIdentificationNumbers == null) {
            this.vehicleIdentificationNumbers = new ArrayList<>();
        }
        this.vehicleIdentificationNumbers.add(blReferenceNumber);
    }

    public void addTariffNumbers(String blReferenceNumber) {
        if (this.tariffNumbers == null) {
            this.tariffNumbers = new ArrayList<>();
        }
        this.tariffNumbers.add(blReferenceNumber);
    }

    public void addInvoiceNumbers(String blReferenceNumber) {
        if (this.invoiceNumbers == null) {
            this.invoiceNumbers = new ArrayList<>();
        }
        this.invoiceNumbers.add(blReferenceNumber);
    }

    private void setCarrier(TransactionParty party) {
        if (ElasticsearchSupport.CARRIER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setCarrierName(party.getPartyName());
            setCarrierScac(party.getPartyScac());
            setCarrierId(party.getPartyINTTRACompanyId());
        }
    }

    private void setRequestor(TransactionParty party) {
        if (ElasticsearchSupport.REQUESTOR_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setRequestorName(party.getPartyName());
            setRequestorId(party.getPartyINTTRACompanyId());
        }
    }

    private void setConsignee(TransactionParty party) {
        if (ElasticsearchSupport.CONSIGNEE_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setConsigneeName(party.getPartyName());
            setConsigneeId(party.getPartyINTTRACompanyId());
        }
    }

    private void setForwarder(TransactionParty party) {
        if (ElasticsearchSupport.FORWARD_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setForwarderName(party.getPartyName());
            setForwarderId(party.getPartyINTTRACompanyId());
        }
    }

    private void setShipper(TransactionParty party) {
        if (ElasticsearchSupport.SHIPPER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setShipperName(party.getPartyName());
            setShipperId(party.getPartyINTTRACompanyId());
        }
    }

    private void setContractParty(TransactionParty party) {
        if (ElasticsearchSupport.CONTRACT_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setContractPartyName(party.getPartyName());
            setContractPartyId(party.getPartyINTTRACompanyId());
        }
    }

    private void setFreightPayer(TransactionParty party) {
        if (ElasticsearchSupport.FREIGHT_PAYER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setFreightPayerName(party.getPartyName());
            setFreightPayerId(party.getPartyINTTRACompanyId());
        }
    }

    private void setMainNotifyParty(TransactionParty party) {
        if (ElasticsearchSupport.MAIN_NOTIFY_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setMainNotifyPartyName(party.getPartyName());
            setMainNotifyPartyId(party.getPartyINTTRACompanyId());
        }
    }

    private void setBillOfLadingRecipient(TransactionParty party) {
        if (ElasticsearchSupport.BL_RECIPIENT_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setBillOfLadingRecipientName(party.getPartyName());
            setBillOfLadingRecipientId(party.getPartyINTTRACompanyId());
        }
    }

    private void setExporter(TransactionParty party) {
        if (ElasticsearchSupport.EXPORTER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setExporterName(party.getPartyName());
            setExporterId(party.getPartyINTTRACompanyId());
        }
    }

    private void setGoodsOwner(TransactionParty party) {
        if (ElasticsearchSupport.GOODS_OWNER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setGoodsOwnerName(party.getPartyName());
            setGoodsOwnerId(party.getPartyINTTRACompanyId());
        }
    }

    private void setToOrder(TransactionParty party) {
        if (ElasticsearchSupport.TO_ORDER_PARTY_TYPE.equals(party.getPartyRole().name())) {
            setToOrderName(party.getPartyName());
            setToOrderId(party.getPartyINTTRACompanyId());
        }
    }

    private void setParties(List<TransactionParty> parties) {
        for (TransactionParty party : parties) {
            setCarrier(party);
            setConsignee(party);
            setForwarder(party);
            setRequestor(party);
            setShipper(party);
            setContractParty(party);
            setFreightPayer(party);
            setMainNotifyParty(party);
            setBillOfLadingRecipient(party);
            setExporter(party);
            setGoodsOwner(party);
            setToOrder(party);
            if (companiesWithAccess == null)
                companiesWithAccess = new HashSet<>();
            if (party.getPartyINTTRACompanyId() != null)
                companiesWithAccess.add(party.getPartyINTTRACompanyId());
        }
    }


    public IndexedBL(BLContract contract, String siId) {
        setSiId(siId);
        setState(contract.getState().name());
        setInttraReferenceNumber(contract.getInttraReference());
        setReference(contract.getReferences());
        setParties(contract.getParties());
        setLastModifiedBy("System");

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(ElasticsearchSupport.DATE_FORMAT);

        String date = simpleDateFormat.format(new java.util.Date());
        setLastModifiedDateUtc(date);

        log.info("Indexed Data -> " + Json.toJsonString(this));
    }

    @Override
    public String getId() {
        return getInttraReferenceNumber();
    }
}

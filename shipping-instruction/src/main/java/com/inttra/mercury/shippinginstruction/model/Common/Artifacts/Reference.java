package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.shippinginstruction.model.Common.Types.ContactType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.shippinginstruction.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class Reference {
    private String carrierBookingNumber;
    private List<String> billOfLadingNumbers  = new ArrayList<String>();
    private List<String> shipperReferenceNumber  = new ArrayList<String>();
    private List<String> forwarderReferenceNumber  = new ArrayList<String>();
    private String transactionNumber;
    private String exporterReferenceNumber;
    private List<String> purchaseOrderNumber  = new ArrayList<String>();
    private List<String> contractReferenceNumber  = new ArrayList<String>();
    private List<String> consigneeOrderNumber  = new ArrayList<String>();
    private List<String> invoiceNumber  = new ArrayList<String>();
    private List<String> letterOfCreditNumber  = new ArrayList<String>();
    private List<String> exportLicenseNumber  = new ArrayList<String>();
    private List<String> customsHouseBrokerReference  = new ArrayList<String>();
    private List<String> governmentReferenceNumber  = new ArrayList<String>();
    private List<String> contractNumber  = new ArrayList<String>();
}

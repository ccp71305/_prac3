package com.inttra.mercury.bl.resources.dto.wavebl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@AllArgsConstructor
public class TitleDocumentSummaryADto {
    private String from;
    private String to;
    private String externalUserId;
    private Integer thirdPartyId;
    private String eblNumber;
    private String shipmentReference;
    private String shippersReference;
    private String thirdPartyReferenceId;
    private String shipperName;
    private String consigneeName;
    private String issuerName;
    private String titleHolderName; //Will be provided only if the requesting Business Unit has the possession
    private Long timestamp; // Latest signature timestamp - Unix epoch with millisecond precision of when the title transaction was created
    private String status; // The status of this Document 	M	Not used by Inttra
    private String titleStatus;
    private UniqueDocumentLimitedActionsDto availableActions;
    private String documentId; // WaveBL document Id
    private byte[] document; // Base 64	M 	One of document or documentMachineData
    private byte[] documentMachineData;	// Base 64		For example: DCSA JSON file
    private String accessToken; // String	M	A temporary access Token that is assigned to the Integration user of this organization
    private IdentifyingCodeDto[] identifyingCodes;
    private TitleSignatureDto[] titleSignatures;
}

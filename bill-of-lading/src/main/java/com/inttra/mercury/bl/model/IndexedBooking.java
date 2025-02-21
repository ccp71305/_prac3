package com.inttra.mercury.bl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndexedBooking {
	private java.util.Date expiresOn;

	private Set<String> companyIds;

	private OffsetDateTime createdDateUtc;

	private OffsetDateTime lastModifiedDateUtc;

	private String state;

	private String carrierScac;

	private String carrierId;

	private String shipmentId;

	private String carrierReferenceNumber;

	private String inttraReferenceNumber;

	private List<String> shipperReferenceNumbers;

	private List<String> forwarderReferenceNumbers;

	private List<String> billOfLadingNumbers;

	private List<String> consigneeReferenceNumbers;

	private Location placeOfCarrierReceipt;

	private Location placeOfCarrierDelivery;

	private Location portOfLoad;

	private Location portOfDischarge;

	private boolean coreBooking;
}

package com.inttra.mercury.containertracking.model;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class ContainerTrackingEventMessage {
	private long txSetHdrNumber;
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
	private String zip;
	private Geography statusLocation;
	private ContainerType equipmentType;
	private String fullEmptyIndicatorDescription;
	private String statusDescription;
}

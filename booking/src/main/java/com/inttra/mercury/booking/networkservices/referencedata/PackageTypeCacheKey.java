package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackageTypeCacheKey {
	private PackageTypeCodeType packageTypeCodeType;
	private String packageTypeCodeValue;
}

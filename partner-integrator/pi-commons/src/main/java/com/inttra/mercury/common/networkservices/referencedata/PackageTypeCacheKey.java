package com.inttra.mercury.common.networkservices.referencedata;

import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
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

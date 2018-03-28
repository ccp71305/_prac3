package com.inttra.mercury.booking.networkservices.referencedata.model;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackageTypeParam {

    PackageTypeCodeType packageTypeCodeType;
    String packageTypeCodeValue;
}

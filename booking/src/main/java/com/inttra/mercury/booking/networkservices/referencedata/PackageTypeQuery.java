package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class PackageTypeQuery {

    private static final String STANDARD_NAME = "standardname";
    private static final String SHORT_NAME = "shortName";
    private static final String EDIFACT_CODE = "edifactCode";
    private static final String X12_CODE = "x12Code";
    private static final String XML_CODE = "xmlCode";
    private static final String STATUS_CODE = "statusCode";
    private static final String ACTIVE = "active";

    private PackageTypeCodeType packageTypeCodetype;
    private String packageTypeCodeValue;

    public Map<String, String> toMap() {
        ImmutableMap.Builder<String, String> mapBuilder = ImmutableMap.builder();

        switch (packageTypeCodetype) {
            case StandardName:
                mapBuilder.put(STANDARD_NAME, packageTypeCodeValue);
                break;

            case ShortName:
                mapBuilder.put(SHORT_NAME, packageTypeCodeValue);
                break;

            case EDI:
                mapBuilder.put(EDIFACT_CODE, packageTypeCodeValue);
                break;

            case X12:
                mapBuilder.put(X12_CODE, packageTypeCodeValue);
                break;

            case Xml:
                mapBuilder.put(XML_CODE, packageTypeCodeValue);
                break;

            default:
                break;
        }

        mapBuilder.put(STATUS_CODE, ACTIVE);
        return mapBuilder.build();
    }
}

package com.inttra.mercury.watermill.bookingaperak.type;

import com.e2open.watermill.proto.logistics.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;

public enum CountryCodeTypeMap {

    ISO(CountryCodeType.ISO, Country.CountryCodeType.COUNTRY_CODE_TYPE_ISO),
    DEFAULT(null, Country.CountryCodeType.COUNTRY_CODE_TYPE_UNSPECIFIED);

    private final CountryCodeType contractValue;
    private final Country.CountryCodeType protobufValue;

    CountryCodeTypeMap(CountryCodeType contractValue, Country.CountryCodeType protobufValue) {
        this.contractValue = contractValue;
        this.protobufValue = protobufValue;
    }

    public static Country.CountryCodeType resolve(CountryCodeType contractValue) {
        CountryCodeTypeMap[] values = CountryCodeTypeMap.values();
        for (CountryCodeTypeMap val : values) {
            if (val.contractValue == contractValue)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

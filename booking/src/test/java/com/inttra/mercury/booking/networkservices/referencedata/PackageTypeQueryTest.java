package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class PackageTypeQueryTest {

    @Test
    public void toMap_returnsMapWithStandardNameWhenCodeTypeIsStandardName() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.StandardName)
                .packageTypeCodeValue("StandardValue")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("standardname"), "StandardValue");
    }

    @Test
    public void toMap_returnsMapWithShortNameWhenCodeTypeIsShortName() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.ShortName)
                .packageTypeCodeValue("ShortValue")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("shortName"), "ShortValue");
    }

    @Test
    public void toMap_returnsMapWithEdifactCodeWhenCodeTypeIsEDI() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.EDI)
                .packageTypeCodeValue("EDIValue")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("edifactCode"), "EDIValue");
    }

    @Test
    public void toMap_returnsMapWithX12CodeWhenCodeTypeIsX12() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.X12)
                .packageTypeCodeValue("X12Value")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("x12Code"), "X12Value");
    }

    @Test
    public void toMap_returnsMapWithXmlCodeWhenCodeTypeIsXml() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.Xml)
                .packageTypeCodeValue("XmlValue")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("xmlCode"), "XmlValue");
    }

    @Test
    public void toMap_returnsMapWithImoCodeWhenCodeTypeIsIMO() {
        PackageTypeQuery query = PackageTypeQuery.builder()
                .packageTypeCodetype(PackageTypeCodeType.IMO)
                .packageTypeCodeValue("IMOValue")
                .build();

        Map<String, String> result = query.toMap();

        Assertions.assertEquals(result.size(), 1);
        Assertions.assertEquals(result.get("imoCode"), "IMOValue");
    }
}

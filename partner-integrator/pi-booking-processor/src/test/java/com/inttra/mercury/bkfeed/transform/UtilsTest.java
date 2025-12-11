package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;

class UtilsTest {

    @Test
    void testGetDateFormatWithValidValues() {
        assertEquals(DateFormat.CCYYMMDD, Utils.getDateFormat(PIDateFormatValues.CCYYMMDD));
        assertEquals(DateFormat.CCYYMMDDHHMM, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMM));
        assertEquals(DateFormat.CCYYMMDDHHMMSS, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMMSS));
    }

    @Test
    void testGetDateFormatWithNull() {
        assertNull(Utils.getDateFormat(null));
    }

    @Test
    void testGetCountryFromPICountryType() {
        PICountryType piCountry = new PICountryType();
        piCountry.setName("United States");
        PICountryCodeType code = new PICountryCodeType();
        code.setValue("US");
        piCountry.setCode(code);
        
        Country result = Utils.getCountry(piCountry);
        assertNotNull(result);
        assertEquals("United States", result.getCountryName());
        assertEquals("US", result.getCountryCodeValue());
        assertEquals(CountryCodeType.ISO, result.getCountryCodeType());
    }

    @Test
    void testGetCountryFromPICountryTypeWithNull() {
        assertNull(Utils.getCountry((PICountryType) null));
    }

    @Test
    void testGetCountryFromPICountryCodeType() {
        PICountryCodeType piCountryCode = new PICountryCodeType();
        piCountryCode.setValue("US");
        
        Country result = Utils.getCountry(piCountryCode);
        assertNotNull(result);
        assertEquals("US", result.getCountryCodeValue());
        assertEquals(CountryCodeType.ISO, result.getCountryCodeType());
    }

    @Test
    void testGetCountryFromPICountryCodeTypeWithNull() {
        assertNull(Utils.getCountry((PICountryCodeType) null));
    }

    @Test
    void testGetBooleanFromIndicatorValues() {
        assertTrue(Utils.getBooleanFromIndicatorValues(IndicatorTypeValues.TRUE));
        assertFalse(Utils.getBooleanFromIndicatorValues(IndicatorTypeValues.FALSE));
        assertNull(Utils.getBooleanFromIndicatorValues(null));
    }

    @Test
    void testGetInttraReferenceNumberWithNull() {
        assertNull(Utils.getInttraReferenceNumber(null));
    }

    @Test
    void testGetCurrentVersionIdentifierWithNull() {
        assertNull(Utils.getCurrentVersionIdentifier(null));
    }

    @Test
    void testGetBookingDateWithNull() {
        assertNull(Utils.getBookingDate(null, null));
    }

    @Test
    void testGetTransactionContactWithNull() {
        assertNull(Utils.getTransactionContact(null));
    }

    @Test
    void testGetVolumeWithNull() {
        assertNull(Utils.getVolume(null));
    }

    @Test
    void testGetWeightWithNull() {
        assertNull(Utils.getWeight(null));
    }

    @Test
    void testGetTemperatureWithNull() {
        assertNull(Utils.getTemperature(null));
    }

    @Test
    void testGetManifestFilerWithNull() {
        assertNull(Utils.getManifestFiler(null));
    }

    @Test
    void testGetInttraCompanyIdWithNull() {
        assertNull(Utils.getInttraCompanyId(null));
    }

    @Test
    void testGetAddressWithNull() {
        assertNull(Utils.getAddress((PIAddressType) null));
    }

    @Test
    void testGetContactListWithNull() {
        assertNull(Utils.getContactList(null));
    }

    @Test
    void testGetDimensionWithNull() {
        assertNull(Utils.getDimension(null));
    }

    @Test
    void testGetGoodsReferenceWithNull() {
        assertNull(Utils.getGoodsReference(null));
    }

    @Test
    void testGetOutOfGaugeDetailsWithNull() {
        assertNull(Utils.getOutOfGaugeDetails(null));
    }

    @Test
    void testGetSpecialServiceWithNull() {
        assertNull(Utils.getSpecialService(null));
    }

    @Test
    void testGetMessageChannelWithNull() {
        assertNull(Utils.getMessageChannel(null));
    }

    @Test
    void testCalcExpiresOn() {
        java.util.Date result = Utils.calcExpiresOn();
        assertNotNull(result);
        assertTrue(result.after(new java.util.Date()));
    }

    @Test
    void testGetNewBookingId() {
        String bookingId = Utils.getNewBookingId();
        assertNotNull(bookingId);
        assertFalse(bookingId.contains("-"));
        assertEquals(32, bookingId.length());
    }

    @Test
    void testGetSplitGoodDetails() {
        var result = Utils.getSplitGoodDetails("EQUIP123", 10, null, null);
        assertNotNull(result);
        assertEquals("EQUIP123", result.getEquipmentIdentifier());
        assertEquals(10, result.getPackageCount());
    }

    @Test
    void testPackageTypeEdiConstant() {
        assertEquals("EDI", Utils.PACKAGE_TYPE_EDI);
    }

    @Test
    void testGetVolumeWithValues() {
        PIVolumeType piVolume = new PIVolumeType();
        piVolume.setValue(BigDecimal.valueOf(100.5));
        
        var result = Utils.getVolume(piVolume);
        assertNotNull(result);
        assertEquals("100.5", result.getVolumeValue());
    }

    @Test
    void testGetWeightWithValues() {
        PIWeightType piWeight = new PIWeightType();
        piWeight.setValue(BigDecimal.valueOf(1000.25));
        
        var result = Utils.getWeight(piWeight);
        assertNotNull(result);
        assertEquals("1000.25", result.getWeightValue());
    }

    @Test
    void testGetTemperatureWithValues() {
        PITemperatureType piTemp = new PITemperatureType();
        piTemp.setValue(BigDecimal.valueOf(-18.5));
        
        var result = Utils.getTemperature(piTemp);
        assertNotNull(result);
        assertEquals("-18.5", result.getValue());
    }
}

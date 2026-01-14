package com.inttra.mercury.booking.outbound.services;

import org.junit.jupiter.api.Test;

public class DGSPSNPreferenceTest {

    @Test
    public void testDGSPSNFormatting_removeTrailingLowercase() {
        String psn = "AMMONIUM PICRATE dry or wetted with less than 10% water, by mass";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("AMMONIUM PICRATE"));
    }


    @Test
    public void testDGSPSNFormatting_retainAllLowercase() {
        String psn = "ammonium picrate dry or wetted with less than 10% water, by mass";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("ammonium picrate dry or wetted with less than 10% water, by mass"));
    }
    
    
}

package com.inttra.mercury.booking.outbound.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.subscription.model.PreferenceBasedEnhancements;

@ExtendWith(MockitoExtension.class)

public class DGSPSNPreferenceTest {
    
    ParticipantAddOnService participantAddOnService;
    
    @BeforeEach
    public void setup() {
        participantAddOnService = Mockito.mock(ParticipantAddOnService.class);
    }
    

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
    
    @Test
    public void testDGSPSNFormatting_retainInBetweenLowercase() {
        String psn = "SULPHURIC ACID with not more than 51% acid or BATTERY FLUID, ACID";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("SULPHURIC ACID with not more than 51% acid or BATTERY FLUID, ACID"));

        psn = "1-PENTENE (n-AMYLENE)";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("1-PENTENE (n-AMYLENE)"));
    }

     @Test
    public void testDGSPSNFormatting_retainLowercaseBefore() {
        String psn = "n-BUTYLAMINE";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("n-BUTYLAMINE"));

        psn = "iso-PROPANOL solution 50%";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("iso-PROPANOL"));

        psn = "tert-BUTYL HYDROPEROXIDE";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("tert-BUTYL HYDROPEROXIDE"));
    }

    @Test
    public void testDGSPSNFormatting_noLowercase() {
        String psn = "SULPHURIC ACID";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("SULPHURIC ACID"));
    }

    @Test
    public void testDGSPSNFormatting_emptyOrNull() {
        String psn = "";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals(""));

        psn = null;
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN == null);
    }

    @Test
    public void testDGSPSNFormatting_combination() {
        String psn = "1,1,1,2-TETRAFLUOROETHANE (REFRIGERANT GAS R 134a)";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("1,1,1,2-TETRAFLUOROETHANE (REFRIGERANT GAS R 134"));

    }

    @Test
    public void testDGSPSNFormatting_trailingBrackets() {
        // Test trimming of square bracket
        String psn = "CHEMICAL NAME [description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        // Test trimming of curly bracket
        psn = "CHEMICAL NAME {description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));
    }

    @Test
    public void testDGSPSNFormatting_multipleTrailingSpaces() {
        // Test trimming multiple consecutive spaces
        String psn = "CHEMICAL NAME    description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));
    }

    @Test
    public void testDGSPSNFormatting_mixedTrailingCharacters() {
        // Test trimming mixed whitespace and special characters
        String psn = "CHEMICAL NAME  ( [ { description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));
    }

    @Test
    public void testDGSPSNFormatting_blankString() {
        // Test with only whitespace
        String psn = "   ";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("   "));
    }

    @Test
    public void testDGSPSNFormatting_onlyUppercaseWithTrailingSpace() {
        // Test all uppercase with trailing space before lowercase
        String psn = "CHEMICAL description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL"));
    }

    @Test
    public void testDGSPSNFormatting_trailingParenthesisOnly() {
        // Test with only opening parenthesis to trim
        String psn = "CHEMICAL (lowercase";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL"));
    }

    @Test
    public void testDGSPSNFormatting_trailingPeriod() {
        // Test that period is retained in trailing position
        String psn = "CHEMICAL NAME. description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME."));
    }

    @Test
    public void testDGSPSNFormatting_trailingSpecialSymbols() {
        // Test removal of various special symbols except period
        String psn = "CHEMICAL NAME! description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME@ description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME# description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME$ description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME% description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME* description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME+ description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));

        psn = "CHEMICAL NAME= description";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME"));
    }

    @Test
    public void testDGSPSNFormatting_trailingAlphanumeric() {
        // Test that alphanumeric characters at the boundary are not trimmed
        String psn = "CHEMICAL NAME9      description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME9"));
    }

    @Test
    public void testDGSPSNFormatting_multiplePeriods() {
        // Test multiple periods in trailing position
        String psn = "CHEMICAL NAME... description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME..."));
    }

    @Test
    public void testDGSPSNFormatting_mixedSymbolsWithPeriod() {
        // Test mixed symbols with period retained
        String psn = "CHEMICAL NAME.!@ description";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CHEMICAL NAME."));
    }

     @Test
    public void testDGSPSNFormatting_random() {
       
        String psn = "CALCIUM HYDROXIDE.Hydrated or wetted.";
        String formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CALCIUM HYDROXIDE.H"));

        psn = "FIBRES or FABRICS, ANIMAL or VEGETABLE or SYNTHETIC, N.O.S... with oil";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("FIBRES or FABRICS, ANIMAL or VEGETABLE or SYNTHETIC, N.O.S..."));

        psn = "TEST QA test. 123";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("TEST QA"));

        psn = "TEST_test(qa)50%";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("TEST"));

        psn = "CALCIUM HYDROXIDE - SINGLE QUOTE ' lowercase after";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("CALCIUM HYDROXIDE - SINGLE QUOTE"));

         psn = "CALCIUM HYDROXIDE - \"WITHIN QUOTES AND NO LOWERCASE\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("CALCIUM HYDROXIDE - \"WITHIN QUOTES AND NO LOWERCASE\""));

          psn = "CALCIUM HYDROXIDE - \"lowercase in quotes\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CALCIUM HYDROXIDE"));

        psn = "CALCIUM \" HYDROXIDE - \"lowercase in quotes\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn);
        assert(formattedPSN.equals("CALCIUM \" HYDROXIDE"));

        psn = "\"within quotes no uppercase\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("\"within quotes no uppercase\""));

        psn = "CALCIUM HYDROXIDE - \"Hydrated or wetted\".";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("CALCIUM HYDROXIDE - \"H"));

        psn = "\"WITHIN QUOTES NO LOWERCASE\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("\"WITHIN QUOTES NO LOWERCASE\""));


        psn = "Test TEST 123 @-\"\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("Test TEST 123 @-\"\""));

        psn = "TEST@-\"\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("TEST@-\"\""));

        psn = "test@-\"\"";
        formattedPSN = ServiceHelper.formatDGSProperShippingName(psn); 
        assert(formattedPSN.equals("test@-\"\""));

    }

    @Test
    public void testFormatPSNPreferenceExists() {
        // Verify that FORMAT_PSN preference exists in PreferenceBasedEnhancements enum
        PreferenceBasedEnhancements formatPSN = PreferenceBasedEnhancements.FORMAT_PSN;
        assertNotNull(formatPSN, "FORMAT_PSN preference should exist in PreferenceBasedEnhancements enum");
        assertEquals("Format PSN for DGS", formatPSN.getCode(), "FORMAT_PSN code should be 'Format PSN for DGS'");
    }

    @Test
    public void testNoPreferenceHasDGS() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create mock contract with dangerous goods
        BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGood = new DangerousGoods();
        String originalPSN = "AMMONIUM PICRATE dry or wetted with less than 10% water, by mass";
        dangerousGood.setShippingName(originalPSN);
        
        List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
        dangerousGoodsList.add(dangerousGood);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        
        // Create preferences list without FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.CUSTOMS_BROKER.getCode());
        
        // Call processPreference without FORMAT_PSN preference
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify the shipping name was NOT formatted (remains unchanged)
        assertEquals("AMMONIUM PICRATE dry or wetted with less than 10% water, by mass", dangerousGood.getShippingName());
    }

    @Test
    public void testHasPreferenceHasDGS() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create mock contract with dangerous goods
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGood = new DangerousGoods();
        String originalPSN = "AMMONIUM PICRATE dry or wetted with less than 10% water, by mass";
        dangerousGood.setShippingName(originalPSN);
        
        List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
        dangerousGoodsList.add(dangerousGood);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference with FORMAT_PSN preference
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify the shipping name was formatted
        assertEquals("AMMONIUM PICRATE", contract.getPackageDetails().get(0).getDangerousGoods().get(0).getShippingName());
    }

    @Test
    public void testHasPreferenceNullPackageDetails() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with null package details
        BookingRequestContract contract = new BookingRequestContract();
        contract.setPackageDetails(null);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference - should not throw exception
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify no exception was thrown and packageDetails is still null
        assertEquals(null, contract.getPackageDetails());
    }

    @Test
    public void testHasPreferenceEmptyPackageDetails() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with empty package details
        BookingRequestContract contract = new BookingRequestContract();
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference - should not throw exception
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify no exception was thrown and packageDetails is still empty
        assertEquals(0, contract.getPackageDetails().size());
    }

    @Test
    public void testHasPreferenceNullDangerousGoods() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with package details but null dangerous goods
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setDangerousGoods(null);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference - should not throw exception
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify no exception was thrown and dangerous goods is still null
        assertEquals(null, contract.getPackageDetails().get(0).getDangerousGoods());
    }

    @Test
    public void testHasPreferenceEmptyDangerousGoods() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with package details but empty dangerous goods
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
        packageDetails.setDangerousGoods(dangerousGoodsList);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference - should not throw exception
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify no exception was thrown and dangerous goods is still empty
        assertEquals(0, contract.getPackageDetails().get(0).getDangerousGoods().size());
    }

    @Test
    public void testHasPreferenceMultiplePackageDetailsWithMultipleDangerousGoods() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with multiple package details
        BookingRequestContract contract = new BookingRequestContract();
        
        // First package detail with two dangerous goods
        PackageDetails packageDetails1 = new PackageDetails();
        DangerousGoods dangerousGood1 = new DangerousGoods();
        dangerousGood1.setShippingName("SULPHURIC ACID with not more than 51% acid");
        DangerousGoods dangerousGood2 = new DangerousGoods();
        dangerousGood2.setShippingName("CALCIUM HYDROXIDE dry or wetted");
        
        List<DangerousGoods> dangerousGoodsList1 = new ArrayList<>();
        dangerousGoodsList1.add(dangerousGood1);
        dangerousGoodsList1.add(dangerousGood2);
        packageDetails1.setDangerousGoods(dangerousGoodsList1);
        
        // Second package detail with one dangerous good
        PackageDetails packageDetails2 = new PackageDetails();
        DangerousGoods dangerousGood3 = new DangerousGoods();
        dangerousGood3.setShippingName("AMMONIUM PICRATE dry or wetted with less than 10% water, by mass");
        
        List<DangerousGoods> dangerousGoodsList2 = new ArrayList<>();
        dangerousGoodsList2.add(dangerousGood3);
        packageDetails2.setDangerousGoods(dangerousGoodsList2);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails1);
        packageDetailsList.add(packageDetails2);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference with FORMAT_PSN preference
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify all shipping names were formatted
        // "SULPHURIC ACID with..." gets trimmed to "SULPHURIC ACID" (lowercase after last uppercase)
        assertEquals("SULPHURIC ACID", 
                    contract.getPackageDetails().get(0).getDangerousGoods().get(0).getShippingName());
        assertEquals("CALCIUM HYDROXIDE", 
                    contract.getPackageDetails().get(0).getDangerousGoods().get(1).getShippingName());
        assertEquals("AMMONIUM PICRATE", 
                    contract.getPackageDetails().get(1).getDangerousGoods().get(0).getShippingName());
    }

    @Test
    public void testHasPreferenceWithNullShippingName() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with dangerous goods having null shipping name
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGood = new DangerousGoods();
        dangerousGood.setShippingName(null);
        
        List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
        dangerousGoodsList.add(dangerousGood);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference - should not throw exception
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify shipping name remains null
        assertEquals(null, contract.getPackageDetails().get(0).getDangerousGoods().get(0).getShippingName());
    }

    @Test
    public void testHasPreferenceWithEmptyShippingName() {
        ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
        ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);
        
        // Create contract with dangerous goods having empty shipping name
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGood = new DangerousGoods();
        dangerousGood.setShippingName("");
        
        List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
        dangerousGoodsList.add(dangerousGood);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        packageDetailsList.add(packageDetails);
        contract.setPackageDetails(packageDetailsList);
        
        // Create preferences list with FORMAT_PSN
        List<String> includeEnhancements = new ArrayList<>();
        includeEnhancements.add(PreferenceBasedEnhancements.FORMAT_PSN.getCode());
        
        // Call processPreference
        serviceHelper.processPreference(includeEnhancements, contract, "testWorkflowId");
        
        // Verify shipping name remains empty
        assertEquals("", contract.getPackageDetails().get(0).getDangerousGoods().get(0).getShippingName());
    }

}


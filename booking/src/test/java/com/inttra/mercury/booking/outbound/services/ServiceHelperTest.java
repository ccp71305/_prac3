package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.util.Json;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ServiceHelperTest {
    
    public static final List<String> SPECIAL_CHARS = 
        Arrays.asList("Š", "š", "Ù", "Ú", "û", "ü", "×", "÷", "²", "å", "œ", "Ü", "ù", "ú", "Ž", "ñ", "æ", "ï", "Ï", "Ï", 
                "Þ", "Ì", "ì", "Î", "î", "¢", "Í", "à", "á", "â", "ã", "ä", "ç", "Ľ", "ā", "ă", "ą", "ò", "ó", "ô", "õ", 
                "ö", "ª", "ᵫ", "Ø", "ø", "ð", "Œ", "ÔŽ", "·½", "è", "ë", "é", "ê", "í", "³", "°", "Ã-", "Ò", "Ó", "Ô", "Õ", 
                "Ö", "ž", "¡", "™", "©", "£", "Ñ", "Ÿ", "Ý", "ý", "ÿ", "§", "®", "À", "Á", "Â", "Ã", "Ä", 
                "Å", "Æ", "Ç", "È", "É", "Ê", "Ë");

    ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
    ParticipantAddOnService participantAddOnService = Mockito.mock(ParticipantAddOnService.class);
    ServiceHelper serviceHelper = new ServiceHelper(referenceDataService,participantAddOnService);

    @Test
    public void testProcessSubscriptionPreference() {
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_dgs_preference_disabled_ob.json", BookingRequestContract.class);

        Mockito.when(referenceDataService.getDangerousPackageType(Mockito.eq(PackageTypeCodeType.IMO), Mockito.eq("1A1")))
                .thenReturn(Optional.of(PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").build()));

        serviceHelper.processSubscriptionPreference(SubscriptionPreferences.INCLUDE_LATEST_DGS_IN_EDI, contract);

        contract.calcPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods -> {
            assertThat(dangerousGoods).isNotNull();
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("sadp", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("waste", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("hot", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("emergencySupportContractReference", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("sadp", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("sadt", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("emergencyTemperature", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("controlTemperature", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("endOfHoldingTime", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("exceptedQuantity", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("segregationGroup", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("naNumberApplicable", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("reportableQuantity", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("emergencyResponseGuideNumber", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("inhalantHazard", "true");
        }));

        contract.getEquipments().forEach(equipment -> {
            assertThat(equipment).isNotNull();
            assertThat(equipment).hasFieldOrPropertyWithValue("fumigationDateAndTime", null);
            assertThat(equipment).hasFieldOrPropertyWithValue("fumigationTypeAndAmount", null);
        });

        contract.calcPackageDetails().forEach(packageDetails ->
                assertThat(packageDetails).hasFieldOrPropertyWithValue("typeDescription", "STEEL DRUMS, NON-REMOVABLE HEAD"));

        contract = TestSupport.getBookingContractFromResource(
                "request_dgs_preference_disabled_ob.json", BookingRequestContract.class);
        contract.getPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods
                -> dangerousGoods.setInhalantHazard("true")));
        serviceHelper.processSubscriptionPreference(SubscriptionPreferences.INCLUDE_LATEST_DGS_IN_EDI, contract);
        contract.calcPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods
                -> assertThat(dangerousGoods).hasFieldOrPropertyWithValue("inhalantHazard", "true")));

        contract.getPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods
                -> dangerousGoods.setInhalantHazard("false")));
        serviceHelper.processSubscriptionPreference(SubscriptionPreferences.INCLUDE_LATEST_DGS_IN_EDI, contract);
        contract.calcPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods ->
                assertThat(dangerousGoods).hasFieldOrPropertyWithValue("inhalantHazard", "false")));

    }


    @Test
    public void testDGSPreferenceSevereMarinePollutant() {
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_with_dgs_additional_fields.json", BookingRequestContract.class);
        ServiceHelper.modifyForBackwardCompatibility(contract);
        contract.calcPackageDetails().forEach(packageDetails -> packageDetails.getDangerousGoods().forEach(dangerousGoods -> {
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("marinePollutant", MarinePollutantType.MarinePollutant);
        }));

    }
    
    @Disabled("Temporary till resolution why Jenkins build fails for this test and Jenkins console does not print special characters ")
    public void testSplCharTranslation(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_with_dgs_additional_fields.json", BookingRequestContract.class);
        
        String toJsonPayload = Json.toJsonString(contract);
        SPECIAL_CHARS.stream()
                        .forEach(el-> {
                            assertThat(toJsonPayload).containsPattern(el);
                        });
        
        
        Map<String, Object> vars = serviceHelper.processSubscriptionPreference(SubscriptionPreferences.REMOVEACCENTCHARACTERS, contract);
        
        assertThat(vars).isNotNull().containsKey(ServiceHelper.CONTRACT_PAYLOAD);
        
        String payload = (String)vars.get(ServiceHelper.CONTRACT_PAYLOAD);
        SPECIAL_CHARS.stream()
                .forEach(el-> {
                    assertThat(payload).doesNotContainPattern(el);
                });
    }


    @Test
    public void testCustomsBrokerPreferenceAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,BreakBulk");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertTrue(contract.getTransactionParties().stream()
                .filter(party->party.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().isPresent());

    }



    @Test
    public void testCustomsBrokerPreferenceNotAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","BreakBulk,SomeEnhancement");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertFalse(contract.getTransactionParties().stream()
                .filter(party->party.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().isPresent());
    }


    @Test
    public void testCustomsBrokerNoPreference(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("INCLUDE_LATEST_DGS_IN_EDI","true");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==0);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertFalse(contract.getTransactionParties().stream()
                .filter(party->party.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().isPresent());
    }

    @Test
    public void testShipmentIdentifyingNumberPreferenceAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==3);
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));

    }



    @Test
    public void testShipmentIdentifyingNumberPreferenceNotAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");        
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);
        
        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","BreakBulk,SomeEnhancement");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==2);
        Assert.assertFalse(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));
    }


    @Test
    public void testShipmentIdentifyingNumberNoPreference(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);
        
        Map<String,String> preferences = new HashMap<>();
        preferences.put("INCLUDE_LATEST_DGS_IN_EDI","true");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==0);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==2);
        Assert.assertFalse(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));
       }


    @Test
    public void testNoShipmentIdentifyingNumberPreferenceAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);
       
        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==2);

    }


    @Test
    public void testShipmentIdentifyingNumberPreferenceAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==7);
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));

    }



    @Test
    public void testShipmentIdentifyingNumberPreferenceNotAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","BreakBulk,SomeEnhancement");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==6);
        Assert.assertFalse(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));
    }


    @Test
    public void testShipmentIdentifyingNumberNoPreference_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.ShipmentIdentifyingNumber);
        goodsReference.setValue("SIN01");
        contract.getPackageDetails().get(0).getGoodsReferences().add(goodsReference);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("INCLUDE_LATEST_DGS_IN_EDI","true");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==0);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==6);
        Assert.assertFalse(contract.getPackageDetails().get(0).getGoodsReferences().contains(goodsReference));
    }


    @Test
    public void testNoShipmentIdentifyingNumberPreferenceAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.getPackageDetails().get(0).getGoodsReferences());
        Assert.assertTrue(contract.getPackageDetails().get(0).getGoodsReferences().size()==6);

    }

    @Test
    public void testExcludeCityFromHaulagePartyAddress() {
        // Setup contract with equipment, haulage, haulage point, party, and address with city
        BookingRequestContract contract = new BookingRequestContract();
        EquipmentHaulage haulage = EquipmentHaulage.builder().build();
        TransactionParty party = new TransactionParty();
        com.inttra.mercury.booking.model.Common.Artifacts.Address address = new com.inttra.mercury.booking.model.Common.Artifacts.Address();
        address.setCity("TestCity");
        party.setPartyRole("Consignee");
        party.setAddress(address);
        HaulagePoint point = HaulagePoint.builder().haulageParty(party).build();
        haulage.setPoints(Collections.singletonList(point));
        Equipment equipment = Equipment.builder().haulage(haulage).build();
        contract.setEquipments(Collections.singletonList(equipment));

        // Case 1: Preference does NOT include HaulageParty City Name
        Map<String, String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements", "CustomsBroker");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        ServiceHelper.excludeCityFromHaulagePartyAddress(contract, "workflow1", subscription);
        // City should be removed
        Assert.assertNull(contract.getEquipments().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity());

        // Case 2: Preference DOES include HaulageParty City Name
        address.setCity("TestCity"); // Reset city
        preferences.put("BK_Include_BookingEnhancements", "HaulageParty City Name");
        subscription = Subscription.builder().preferences(preferences).build();
        ServiceHelper.excludeCityFromHaulagePartyAddress(contract, "workflow2", subscription);
        // City should remain
        Assert.assertEquals(contract.getEquipments().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity(), "TestCity");
    }

    @Test
    public void testExcludeDGSVariant_WithNonBookingRequestContract() {
        // Test with ConfirmPendingMessage (not a BookingRequestContract)
        ConfirmPendingMessage confirmMessage = new ConfirmPendingMessage();
        
        // Should not throw exception and should do nothing
        serviceHelper.excludeDGSVariant(confirmMessage);
        
        // Verify no changes occurred (method should just return)
        assertThat(confirmMessage).isNotNull();
    }

    @Test
    public void testExcludeDGSVariant_WithNullPackageDetails() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setPackageDetails(null);
        
        // Should not throw exception
        serviceHelper.excludeDGSVariant(contract);
        
        // calcPackageDetails() returns empty list when packageDetails is null
        assertThat(contract.calcPackageDetails()).isEmpty();
    }

    @Test
    public void testExcludeDGSVariant_WithEmptyPackageDetails() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setPackageDetails(Collections.emptyList());
        
        serviceHelper.excludeDGSVariant(contract);
        
        assertThat(contract.calcPackageDetails()).isEmpty();
    }

    @Test
    public void testExcludeDGSVariant_WithNullDangerousGoods() {
        BookingRequestContract contract = new BookingRequestContract();
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        packageDetails.setDangerousGoods(null);
        contract.setPackageDetails(Arrays.asList(packageDetails));
        
        serviceHelper.excludeDGSVariant(contract);
        
        assertThat(packageDetails.getDangerousGoods()).isNull();
    }

    @Test
    public void testExcludeDGSVariant_WithEmptyDangerousGoods() {
        BookingRequestContract contract = new BookingRequestContract();
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        packageDetails.setDangerousGoods(Collections.emptyList());
        contract.setPackageDetails(Arrays.asList(packageDetails));
        
        serviceHelper.excludeDGSVariant(contract);
        
        assertThat(packageDetails.getDangerousGoods()).isEmpty();
    }

    @Test
    public void testExcludeDGSVariant_WithSingleDangerousGoods() {
        BookingRequestContract contract = new BookingRequestContract();
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dangerousGoods = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dangerousGoods.setUndgNumberVariant("VARIANT123");
        dangerousGoods.setVariantDescription("Test Variant Description");
        dangerousGoods.setApplicableReg("Test Regulation");
        dangerousGoods.setVariant("Test Variant");
        
        packageDetails.setDangerousGoods(Arrays.asList(dangerousGoods));
        contract.setPackageDetails(Arrays.asList(packageDetails));
        
        serviceHelper.excludeDGSVariant(contract);
        
        // Verify all variant fields are set to null
        assertThat(dangerousGoods.getUndgNumberVariant()).isNull();
        assertThat(dangerousGoods.getVariantDescription()).isNull();
        assertThat(dangerousGoods.getApplicableReg()).isNull();
        assertThat(dangerousGoods.getVariant()).isNull();
    }

    @Test
    public void testExcludeDGSVariant_WithMultipleDangerousGoods() {
        BookingRequestContract contract = new BookingRequestContract();
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dgs1 = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dgs1.setUndgNumberVariant("VARIANT1");
        dgs1.setVariantDescription("Description 1");
        dgs1.setApplicableReg("Regulation 1");
        dgs1.setVariant("Variant 1");
        
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dgs2 = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dgs2.setUndgNumberVariant("VARIANT2");
        dgs2.setVariantDescription("Description 2");
        dgs2.setApplicableReg("Regulation 2");
        dgs2.setVariant("Variant 2");
        
        packageDetails.setDangerousGoods(Arrays.asList(dgs1, dgs2));
        contract.setPackageDetails(Arrays.asList(packageDetails));
        
        serviceHelper.excludeDGSVariant(contract);
        
        // Verify all variant fields are set to null for both dangerous goods
        assertThat(dgs1.getUndgNumberVariant()).isNull();
        assertThat(dgs1.getVariantDescription()).isNull();
        assertThat(dgs1.getApplicableReg()).isNull();
        assertThat(dgs1.getVariant()).isNull();
        
        assertThat(dgs2.getUndgNumberVariant()).isNull();
        assertThat(dgs2.getVariantDescription()).isNull();
        assertThat(dgs2.getApplicableReg()).isNull();
        assertThat(dgs2.getVariant()).isNull();
    }

    @Test
    public void testExcludeDGSVariant_WithMultiplePackageDetails() {
        BookingRequestContract contract = new BookingRequestContract();
        
        // First package details with dangerous goods
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails1 = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dgs1 = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dgs1.setUndgNumberVariant("PKG1_VARIANT");
        dgs1.setVariantDescription("Package 1 Description");
        dgs1.setApplicableReg("Package 1 Reg");
        dgs1.setVariant("Package 1 Variant");
        packageDetails1.setDangerousGoods(Arrays.asList(dgs1));
        
        // Second package details with dangerous goods
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails2 = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dgs2 = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dgs2.setUndgNumberVariant("PKG2_VARIANT");
        dgs2.setVariantDescription("Package 2 Description");
        dgs2.setApplicableReg("Package 2 Reg");
        dgs2.setVariant("Package 2 Variant");
        packageDetails2.setDangerousGoods(Arrays.asList(dgs2));
        
        contract.setPackageDetails(Arrays.asList(packageDetails1, packageDetails2));
        
        serviceHelper.excludeDGSVariant(contract);
        
        // Verify all variant fields are set to null for both packages
        assertThat(dgs1.getUndgNumberVariant()).isNull();
        assertThat(dgs1.getVariantDescription()).isNull();
        assertThat(dgs1.getApplicableReg()).isNull();
        assertThat(dgs1.getVariant()).isNull();
        
        assertThat(dgs2.getUndgNumberVariant()).isNull();
        assertThat(dgs2.getVariantDescription()).isNull();
        assertThat(dgs2.getApplicableReg()).isNull();
        assertThat(dgs2.getVariant()).isNull();
    }

    @Test
    public void testExcludeDGSVariant_WithMixedPackageDetails() {
        BookingRequestContract contract = new BookingRequestContract();
        
        // Package with dangerous goods
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageWithDgs = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dgs = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dgs.setUndgNumberVariant("VARIANT_VALUE");
        dgs.setVariantDescription("Description Value");
        dgs.setApplicableReg("Regulation Value");
        dgs.setVariant("Variant Value");
        packageWithDgs.setDangerousGoods(Arrays.asList(dgs));
        
        // Package without dangerous goods
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageWithoutDgs = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        packageWithoutDgs.setDangerousGoods(null);
        
        // Package with empty dangerous goods
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageWithEmptyDgs = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        packageWithEmptyDgs.setDangerousGoods(Collections.emptyList());
        
        contract.setPackageDetails(Arrays.asList(packageWithDgs, packageWithoutDgs, packageWithEmptyDgs));
        
        serviceHelper.excludeDGSVariant(contract);
        
        // Verify dangerous goods with values are cleared
        assertThat(dgs.getUndgNumberVariant()).isNull();
        assertThat(dgs.getVariantDescription()).isNull();
        assertThat(dgs.getApplicableReg()).isNull();
        assertThat(dgs.getVariant()).isNull();
        
        // Verify null and empty lists remain unchanged
        assertThat(packageWithoutDgs.getDangerousGoods()).isNull();
        assertThat(packageWithEmptyDgs.getDangerousGoods()).isEmpty();
    }

    @Test
    public void testExcludeDGSVariant_PreservesOtherDangerousGoodsFields() {
        BookingRequestContract contract = new BookingRequestContract();
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetails = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dangerousGoods = 
            new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        
        // Set variant fields (to be cleared)
        dangerousGoods.setUndgNumberVariant("VARIANT123");
        dangerousGoods.setVariantDescription("Test Variant Description");
        dangerousGoods.setApplicableReg("Test Regulation");
        dangerousGoods.setVariant("Test Variant");
        
        // Set other fields (should be preserved)
        dangerousGoods.setUndgNumber("1234");
        dangerousGoods.setCode("CODE123");
        dangerousGoods.setShippingName("Test Shipping Name");
        dangerousGoods.setEmsNumber("F-A, S-B");
        
        packageDetails.setDangerousGoods(Arrays.asList(dangerousGoods));
        contract.setPackageDetails(Arrays.asList(packageDetails));
        
        serviceHelper.excludeDGSVariant(contract);
        
        // Verify variant fields are cleared
        assertThat(dangerousGoods.getUndgNumberVariant()).isNull();
        assertThat(dangerousGoods.getVariantDescription()).isNull();
        assertThat(dangerousGoods.getApplicableReg()).isNull();
        assertThat(dangerousGoods.getVariant()).isNull();
        
        // Verify other fields are preserved
        assertThat(dangerousGoods.getUndgNumber()).isEqualTo("1234");
        assertThat(dangerousGoods.getCode()).isEqualTo("CODE123");
        assertThat(dangerousGoods.getShippingName()).isEqualTo("Test Shipping Name");
        assertThat(dangerousGoods.getEmsNumber()).isEqualTo("F-A, S-B");
    }
}


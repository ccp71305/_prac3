package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ServiceHelperTest {
    
    public static final List<String> SPECIAL_CHARS = 
        Arrays.asList("Š", "š", "Ù", "Ú", "û", "ü", "×", "÷", "²", "å", "œ", "Ü", "ù", "ú", "Ž", "ñ", "æ", "ï", "Ï", "Ï", 
                "Þ", "Ì", "ì", "Î", "î", "¢", "Í", "à", "á", "â", "ã", "ä", "ç", "Ľ", "ā", "ă", "ą", "ò", "ó", "ô", "õ", 
                "ö", "ª", "ᵫ", "Ø", "ø", "ð", "Œ", "ÔŽ", "·½", "è", "ë", "é", "ê", "í", "³", "°", "Ã-", "Ò", "Ó", "Ô", "Õ", 
                "Ö", "ž", "¡", "™", "©", "£", "Ñ", "Ÿ", "Ý", "ý", "ÿ", "§", "®", "À", "Á", "Â", "Ã", "Ä", 
                "Å", "Æ", "Ç", "È", "É", "Ê", "Ë");

    ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
    ServiceHelper serviceHelper = new ServiceHelper(referenceDataService);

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
    
    
   // -----------

    @Test
    public void testHaulageCityPreferenceAdded(){
        BookingRequestContract contract = TestSupport.getBookingContractFromResource(
                "request_cb.json", BookingRequestContract.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber,HaulageParty City Name");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==3);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isNotBlank(point.getHaulageParty().getAddress().getCity()))));

    }


    @Test
    public void testHaulagePartyPreferenceNotAdded(){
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
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isBlank(point.getHaulageParty().getAddress().getCity()))));

    }


    @Test
    public void testHaulagePartyNoPreference(){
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
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isBlank(point.getHaulageParty().getAddress().getCity()))));
    }
    
    @Test
    public void testHaulagePartyPreferenceAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber,HaulageParty City Name");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==3);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertNotNull(contract);
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isNotBlank(point.getHaulageParty().getAddress().getCity()))));


    }



    @Test
    public void testHaulagePartyPreferenceNotAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);
        
        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","BreakBulk,SomeEnhancement");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==2);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isBlank(point.getHaulageParty().getAddress().getCity()))));
    }


    @Test
    public void testHaulagePartyNoPreference_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);

        Map<String,String> preferences = new HashMap<>();
        preferences.put("INCLUDE_LATEST_DGS_IN_EDI","true");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==0);

        serviceHelper.processPreference(enhancements, contract, null);

        Assert.assertNotNull(contract);
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isBlank(point.getHaulageParty().getAddress().getCity()))));
    }


    @Test
    public void testNoHaulagePartyPreferenceAdded_Confirm(){
        ConfirmPendingMessage contract = TestSupport.getBookingContractFromResource(
                "confirm.json", ConfirmPendingMessage.class);

        contract.calcEquipment().forEach(equipment ->
                equipment.getHaulage().getPoints().forEach(point -> {
                    if (point.getHaulageParty() != null
                            && point.getHaulageParty().getAddress() != null
                            && StringUtils.isNotBlank(point.getHaulageParty().getAddress().getCity())) {
                        point.getHaulageParty().getAddress().setCity(null);
                    }
                })
        );

        Map<String,String> preferences = new HashMap<>();
        preferences.put("BK_Include_BookingEnhancements","CustomsBroker,ShipmentIdentifyingNumber,HaulageParty City Name");
        Subscription subscription = Subscription.builder().preferences(preferences).build();
        List<String> enhancements = subscription.getPreferenceMultiSelectValues(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS);
        Assert.assertTrue(enhancements!=null);
        Assert.assertTrue(enhancements.size()==3);
        serviceHelper.processPreference(enhancements, contract, null);
        Assert.assertTrue(contract.getEquipments().stream()
                .allMatch(eq -> eq.getHaulage().getPoints().stream()
                        .allMatch(point -> StringUtils.isBlank(point.getHaulageParty().getAddress().getCity()))));

    }

}
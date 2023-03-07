package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.subscription.SubscriptionPreferences;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ServiceHelperTest {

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
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("waste", false);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("hot", false);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("emergencySupportContractReference", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("sadp", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("sadt", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("emergencyTemperature", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("controlTemperature", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("endOfHoldingTime", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("exceptedQuantity", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("segregationGroup", null);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("naNumberApplicable", false);
            assertThat(dangerousGoods).hasFieldOrPropertyWithValue("reportableQuantity", false);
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
}
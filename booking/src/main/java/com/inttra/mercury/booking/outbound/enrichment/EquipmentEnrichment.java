package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.DROP_SHIPFROM_SHIPTO_FROM_MERCHANT_HAULAGE;

@Slf4j
public class EquipmentEnrichment {
    private static final List<BookingState> excludedStateList =
            Arrays.asList(BookingState.CANCEL, BookingState.DECLINE);
    private final ReferenceDataService referenceDataService;

    @Inject
    public EquipmentEnrichment(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public void enrichEquipments(Contract contract, boolean convertContainerCodes, Subscription subscription) {
        if (!excludedStateList.contains(contract.getBookingStateValue())) {
            contract.calcEquipment().forEach(equipment ->
                    enrichEquipment(equipment, convertContainerCodes, contract.getBookingStateValue(), subscription));
        }
    }

    private void enrichEquipment(Equipment equipment, boolean convertContainerCodes, BookingState bookingState,
                                 Subscription subscription) {
        // Convert ISO Container type to ISO Group code.
        if (convertContainerCodes) {
            convertContainerCode(equipment);
        }
        dropShipFromAndShipToBasedOnHaulageArrangement(equipment, bookingState, subscription);
    }

    private void convertContainerCode(Equipment equipment) {
        if (equipment.getEquipmentSizeCode() != null
                && EquipmentSizeCodeType.ISO.equals(equipment.getEquipmentSizeCode().getSizeCodeType())
                && !Strings.isNullOrEmpty(equipment.getEquipmentSizeCode().getSizeCodeValue())) {
            Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(
                    equipment.getEquipmentSizeCode().getSizeCodeValue());
            containerType.ifPresent(contnerType -> equipment.getEquipmentSizeCode().setSizeCodeValue(contnerType.getGroupCode()));
        }
    }

    void dropShipFromAndShipToBasedOnHaulageArrangement(Equipment equipment, BookingState bookingState,
                                                        Subscription subscription) {
        if (!bookingState.isCarrierStatus() && null != subscription && subscription.getEDIActions().size() > 0 
            && subscription.isPreferenceEnabled(DROP_SHIPFROM_SHIPTO_FROM_MERCHANT_HAULAGE)) {
            
            EquipmentHaulage haulage = equipment.getHaulage();
            if (haulage != null
                    && haulage.getPoints() != null
                    && !haulage.getPoints().isEmpty()) {
                HaulageArrangementType haulageArrangementType = haulage.getArrangementType();
                if (HaulageArrangementType.MerchantCarrier.equals(haulageArrangementType)
                        || HaulageArrangementType.MerchantMerchant.equals(haulageArrangementType)) {
                    haulage.getPoints().removeIf(HaulagePoint::isShipFrom);
                }

                if (HaulageArrangementType.CarrierMerchant.equals(haulageArrangementType)
                        || HaulageArrangementType.MerchantMerchant.equals(haulageArrangementType)) {
                    haulage.getPoints().removeIf(HaulagePoint::isShipTo);
                }
            }
        }
    }
}

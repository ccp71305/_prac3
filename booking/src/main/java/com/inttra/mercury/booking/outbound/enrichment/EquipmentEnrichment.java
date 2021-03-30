package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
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

@Slf4j
public class EquipmentEnrichment {
    private ReferenceDataService referenceDataService;
    private static final List<BookingState> excludedStateList =
        Arrays.asList(BookingState.CANCEL, BookingState.DECLINE);

    @Inject
    public EquipmentEnrichment(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public void enrichEquipments(Contract contract, boolean convertContainerCodes) {
    	if (!excludedStateList.contains(contract.getBookingStateValue())) {
    		contract.calcEquipment().forEach(equipment ->
    		enrichEquipment(equipment, convertContainerCodes, contract.getBookingStateValue()));
    	}
    }

    private void enrichEquipment(Equipment equipment, boolean convertContainerCodes, BookingState bookingState) {
        // Convert ISO Container type to ISO Group code.
        if (convertContainerCodes) {
            convertContainerCode(equipment);
        }
        dropShipFromAndShipToBasedOnHaulageArrangement(equipment, bookingState);
    }

    private void convertContainerCode(Equipment equipment) {
        if (equipment.getEquipmentSizeCode() != null
            && EquipmentSizeCodeType.ISO.equals(equipment.getEquipmentSizeCode().getSizeCodeType())
            && !Strings.isNullOrEmpty(equipment.getEquipmentSizeCode().getSizeCodeValue())) {
            Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(
                    equipment.getEquipmentSizeCode().getSizeCodeValue());
            containerType.ifPresent(contnerType -> {
                    equipment.getEquipmentSizeCode().setSizeCodeValue(contnerType.getGroupCode());
                });
        }
    }

    void dropShipFromAndShipToBasedOnHaulageArrangement(Equipment equipment, BookingState bookingState) {
        if(!bookingState.isCarrierStatus()) {
            EquipmentHaulage haulage = equipment.getHaulage();
            if (haulage != null
                    && haulage.getPoints() != null
                    && haulage.getPoints().size() > 0) {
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

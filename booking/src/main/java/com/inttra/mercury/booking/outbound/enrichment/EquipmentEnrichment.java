package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.MethodNotSupportedException;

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
        // This is because contract.getEquipments() will throw MethodNotSupported Exception
        // for Cancel & decline messages.
        if (!excludedStateList.contains(contract.getBookingStateValue())) {
            try {
                contract.getEquipments().forEach(equipment ->
                    enrichEquipment(equipment, convertContainerCodes));
            } catch (MethodNotSupportedException e) {
                log.error("Equipment Enrichment is not supported for the State : {}",contract.getBookingStateValue());
            }
        }
    }

    private void enrichEquipment(Equipment equipment, boolean convertContainerCodes) {
        // Convert ISO Container type to ISO Group code.
        if (convertContainerCodes) {
            convertContainerCode(equipment);
        }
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
}

package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.apache.http.MethodNotSupportedException;

public class EquipmentEnrichment {
    private ReferenceDataService referenceDataService;
    private static final List<BookingState> excludedStateList =
        Arrays.asList(BookingState.CANCEL, BookingState.DECLINE);

    @Inject
    public EquipmentEnrichment(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public void enrichEquipments(Contract contract, boolean convertContainerCodes) {
        try {
            // This is because contract.getEquipments() will throw MethodNotSupported Exception
            // for Cancel & decline messages.
            if (!excludedStateList.contains(contract.getBookingStateValue())) {
                contract.getEquipments().forEach(equipment ->
                    enrichEquipment(equipment, convertContainerCodes));
            }
        } catch (MethodNotSupportedException mex) {
            mex.printStackTrace();
        } catch (Exception ex) {
            throw ex;
        }
    }

    private void enrichEquipment(Equipment equipment, boolean convertContainerCodes) {
        // Convert ISO Container type to ISO Group code.
        if (convertContainerCodes) {
            convertContainerCode(equipment);
        }
    }

    private void convertContainerCode(Equipment equipment) {
        if (!Strings.isNullOrEmpty(equipment.getIdentifierValue())) {
            Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(equipment.getIdentifierValue());
            containerType.ifPresent(contnerType -> {
                    equipment.setIdentifierValue(contnerType.getGroupCode());
                });
        }
    }
}

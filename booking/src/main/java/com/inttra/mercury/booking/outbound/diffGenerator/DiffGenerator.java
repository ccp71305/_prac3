package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Data
@Slf4j
public class DiffGenerator {

    public static final String EQUIPMENT_CHANGES = "EQUIPMENT_CHANGES" ;

    private EquipmentCompare equipmentCompare;
    private HeaderPartiesCompare headerPartiesCompare;
    private HeaderReferencesCompare headerReferencesCompare;
    private PackageDetailsCompare packageDetailsCompare;
    private TransactionLocationsCompare transactionLocationsCompare;
    private TransportLegCompare transportLegCompare;
    private OtherAttributesCompare otherAttributesCompare;
    private Util util;

    @Inject
    public DiffGenerator(EquipmentCompare equipmentCompare,
                         HeaderPartiesCompare headerPartiesCompare,
                         HeaderReferencesCompare headerReferencesCompare,
                         PackageDetailsCompare packageDetailsCompare,
                         TransactionLocationsCompare transactionLocationsCompare,
                         TransportLegCompare transportLegCompare,
                         OtherAttributesCompare otherAttributesCompare,
                         Util util) {
        this.equipmentCompare = equipmentCompare;
        this.headerPartiesCompare = headerPartiesCompare;
        this.headerReferencesCompare = headerReferencesCompare;
        this.packageDetailsCompare = packageDetailsCompare;
        this.transactionLocationsCompare = transactionLocationsCompare;
        this.transportLegCompare = transportLegCompare;
        this.otherAttributesCompare = otherAttributesCompare;
        this.util = util;
    }

    public MultivaluedHashMap<String, String> differences(Booking booking) {
        MultivaluedHashMap<String, String> changesDetected = new MultivaluedHashMap<>();

        if (booking.getDetails().size() > 1) {
            Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
            Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

            
        }
        return changesDetected;
    }

    public Map<String, List<String>> compareEquipment(List<Equipment> previousEquipment, List<Equipment> presentEquipment) {
        Map<String, List<String>> changes = new HashMap<>();

        int iteration = presentEquipment.size() > previousEquipment.size() ? previousEquipment.size() : presentEquipment.size();
        for (int i = 0; i < iteration; i++) {
            Diff diff = this.util.compare(previousEquipment.get(i), presentEquipment.get(i));
            if (diff.getChanges().size() > 0) {
                //equipmentDiff.translate(diff, presentEquipment.get(i), changes);
            }
        }
        return changes;
    }
}

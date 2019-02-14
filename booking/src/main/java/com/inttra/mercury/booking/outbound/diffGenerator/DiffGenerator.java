package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedHashMap;

import static org.javers.core.diff.ListCompareAlgorithm.LEVENSHTEIN_DISTANCE;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Slf4j
public class DiffGenerator {

    public static final String EQUIPMENT_CHANGES = "EQUIPMENT_CHANGES" ;

    private Javers javers;
    private EquipmentCompare equipmentCompare;
    private HeaderPartiesCompare headerPartiesCompare;
    private HeaderReferencesCompare headerReferencesCompare;
    private PackageDetailsCompare packageDetailsCompare;
    private TransactionLocationsCompare transactionLocationsCompare;
    private TransportLegCompare transportLegCompare;
    private OtherAttributesCompare otherAttributesCompare;

    @Inject
    public DiffGenerator(EquipmentCompare equipmentCompare,
                         HeaderPartiesCompare headerPartiesCompare,
                         HeaderReferencesCompare headerReferencesCompare,
                         PackageDetailsCompare packageDetailsCompare,
                         TransactionLocationsCompare transactionLocationsCompare,
                         TransportLegCompare transportLegCompare,
                         OtherAttributesCompare otherAttributesCompare) {
        this.javers = JaversBuilder.javers()
                .withListCompareAlgorithm(LEVENSHTEIN_DISTANCE)
                .build();
        this.equipmentCompare = equipmentCompare;
        this.headerPartiesCompare = headerPartiesCompare;
        this.headerReferencesCompare = headerReferencesCompare;
        this.packageDetailsCompare = packageDetailsCompare;
        this.transactionLocationsCompare = transactionLocationsCompare;
        this.transportLegCompare = transportLegCompare;
        this.otherAttributesCompare = otherAttributesCompare;
    }

    public MultivaluedHashMap<String, String> differences(Booking booking) {
        MultivaluedHashMap<String, String> changesDetected = new MultivaluedHashMap<>();

        if (booking.getDetails().size() > 1) {
            Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
            Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

            //compare Equipment
            changesDetected.put(EQUIPMENT_CHANGES , equipmentCompare.compareEquipment(previousContract.calcEquipment(), inContract.calcEquipment()));

        }
        return changesDetected;
    }
}

package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor
@Data
@Slf4j
public class DiffGenerator {

    public static final String EQUIPMENT_CHANGES = "EQUIPMENT_CHANGES";

    private EquipmentDiff equipmentDiff;
    private HeaderPartiesDiff headerPartiesDiff;
    private HeaderReferencesDiff headerReferencesDiff;
    private PackageDetailsDiff packageDetailsDiff;
    private TransactionLocationsDiff transactionLocationsDiff;
    private TransportLegDiff transportLegDiff;
    private OtherAttributesDiff otherAttributesDiff;
    private Util util;

    @Inject
    public DiffGenerator(EquipmentDiff equipmentDiff,
                         HeaderPartiesDiff headerPartiesDiff,
                         HeaderReferencesDiff headerReferencesDiff,
                         PackageDetailsDiff packageDetailsDiff,
                         TransactionLocationsDiff transactionLocationsDiff,
                         TransportLegDiff transportLegDiff,
                         OtherAttributesDiff otherAttributesDiff,
                         Util util) {
        this.equipmentDiff = equipmentDiff;
        this.headerPartiesDiff = headerPartiesDiff;
        this.headerReferencesDiff = headerReferencesDiff;
        this.packageDetailsDiff = packageDetailsDiff;
        this.transactionLocationsDiff = transactionLocationsDiff;
        this.transportLegDiff = transportLegDiff;
        this.otherAttributesDiff = otherAttributesDiff;
        this.util = util;
    }

    public List<TranslatedDiff> generateDiff(Booking booking) {

        List<TranslatedDiff> changesDetected = new ArrayList<>();

        if (booking.getDetails().size() > 1) {
            Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
            Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

            //compare Equipment
            try {
                changesDetected.add(equipmentDiff.translate(
                        this.util.compare(previousContract.calcEquipment(), inContract.calcEquipment())
                        , inContract.calcEquipment()
                        , previousContract.calcEquipment().size()));
            } catch (Exception ex) {
                log.info("Error in Equipment Diff :" + ex.getMessage());
            }

            //compare Cargo
            try {
                changesDetected.add(packageDetailsDiff.translate(
                        this.util.compare(previousContract.calcPackageDetails(), inContract.calcPackageDetails())
                        , inContract.calcPackageDetails()
                        , previousContract.calcPackageDetails().size()));
            } catch (Exception ex) {
                log.info("Error in Cargo Diff :" + ex.getMessage());
            }

            /*//Transport Plan
            try {
                changesDetected.add(transportLegDiff.translate(
                        this.util.compare(previousContract.calcTrasnportLegs(), inContract.calcTrasnportLegs())
                        , inContract.calcTrasnportLegs()
                        , previousContract.calcTrasnportLegs().size()));
            } catch (Exception ex) {
                log.info("Error in Transport Plan Diff :" + ex.getMessage());
            }*/

            //removed any null values in List
            changesDetected.removeAll(Collections.singletonList(null));
        }

        return changesDetected;
    }
}

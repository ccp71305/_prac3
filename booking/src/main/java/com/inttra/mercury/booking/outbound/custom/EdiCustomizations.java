package com.inttra.mercury.booking.outbound.custom;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Slf4j
@NoArgsConstructor
/*  KN CustomizationRules
*   Apply the following Customization Rules if Carrier is MSCU or NCLU
*   ==================================================================
*   1. if Carrier is MSCU AND PO is not empty AND SI is not empty AND BN is not blank AND SR does not match BN, OB file is not generated
*   2. if Carrier is NCLU remove PO number in OB file
*      else Remove all existing SI's and Replace SI with PO
*
*/
public class EdiCustomizations {

    public static final String MSCU = "MSCU";
    public static final String NCLU = "NCLU";
    public static final String SUFFIX = "_01";

    //KN Customization for IFTMBC OUT
    public boolean kuehneNagelCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        List<BCReference> references = null;
        ConfirmPendingMessage confirmPendingMessage = null;
        DeclineReplaceMessage declineReplaceMessage = null;
        if (contract.getBookingStateValue().equals(BookingState.CONFIRM) ||
            contract.getBookingStateValue().equals(BookingState.PENDING)) {
            confirmPendingMessage = (ConfirmPendingMessage) contract;
            references = confirmPendingMessage.getReferences();
        } else if (contract.getBookingStateValue().equals(BookingState.DECLINE) ||
                contract.getBookingStateValue().equals(BookingState.REPLACE)) {
            declineReplaceMessage = (DeclineReplaceMessage) contract;
            references = declineReplaceMessage.getReferences();
        }

        if (references != null && !references.isEmpty()) {
            List<BCReference> purchaseOrderNumbers = CustomizationHandler.getReferences(references, BCReferenceType.PurchaseOrderNumber);
            List<BCReference> shipperReferenceNumbers = CustomizationHandler.getReferences(references, BCReferenceType.ShipperReferenceNumber);
            String bookingNumber = CustomizationHandler.getReferenceValue(references, BCReferenceType.BookingNumber);
            String shipmentID = CustomizationHandler.getReferenceValue(references, BCReferenceType.ShipmentID);
            if (customizedCarrierScacs.contains(carrierSCAC)) {
                if (suppressFileForKN(purchaseOrderNumbers, shipperReferenceNumbers, bookingNumber, carrierSCAC)) {
                    log.info("Matched Condition. Suppressing File for KN");
                    return false;
                }

                //When Shipment ID in BGM segment is ended with '_01' , strip off the '_01' from the Shipment ID, else SID will remain as is
                if (StringUtils.isNotBlank(shipmentID) && shipmentID.endsWith(SUFFIX)) {
                    shipmentID = shipmentID.substring(0, shipmentID.length() - 3);
                    references.removeIf(f -> BCReferenceType.ShipmentID == f.getReferenceType());
                    references.add(BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue(shipmentID).build());
                }
                removePurchaseOrderNumbers(references, carrierSCAC);
            }
            if (contract.getBookingStateValue().equals(BookingState.CONFIRM) ||
                    contract.getBookingStateValue().equals(BookingState.PENDING)) {
                confirmPendingMessage.setReferences(references);
            } else if (contract.getBookingStateValue().equals(BookingState.DECLINE) ||
                contract.getBookingStateValue().equals(BookingState.REPLACE)) {
                declineReplaceMessage.setReferences(references);
            }
        }
        return  true;
    }

    private boolean suppressFileForKN(List<BCReference> purchaseOrderNumbers,
                                      List<BCReference> shipperReferenceNumbers,
                                      String bookingNumber,
                                      String carrierScac){
        return MSCU.equalsIgnoreCase(carrierScac)
                && !purchaseOrderNumbers.isEmpty()
                && !shipperReferenceNumbers.isEmpty()
                && StringUtils.isNotBlank(bookingNumber)
                && shipperReferenceNumbers.stream().noneMatch(ref -> bookingNumber.equalsIgnoreCase(ref.getReferenceValue()));
    }

    /*
          To remove the original value in RFF+SI
          To map the value of RFF+ON to RFF+SI ( RFF+ON will be multiple occurrences)
          To remove RFF+ON segments
     */
    private void removePurchaseOrderNumbers(List<BCReference> references, String carrierScac) {
        //Reference Logic
        if (NCLU.equalsIgnoreCase(carrierScac)) {
            references.removeIf(f -> f.getReferenceType() == BCReferenceType.PurchaseOrderNumber);
        } else {
            references.removeIf(f -> f.getReferenceType() == BCReferenceType.ShipperReferenceNumber);
            List<BCReference> purchaseOrderNumbers = CustomizationHandler.getReferences(references, BCReferenceType.PurchaseOrderNumber);
            references.removeIf(f -> f.getReferenceType() == BCReferenceType.PurchaseOrderNumber);

            if (purchaseOrderNumbers != null && !purchaseOrderNumbers.isEmpty()) {
                purchaseOrderNumbers.forEach(ref -> {
                    ref.setReferenceType(BCReferenceType.ShipperReferenceNumber);
                });
                references.addAll(purchaseOrderNumbers);
            }
        }
    }

    //Diageo Customization for IFTMBC OUT
    public boolean diageoCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        if (contract.getBookingStateValue().isCarrierStatus()
                && StringUtils.isNotBlank(contract.getShipmentId())
                && contract.getShipmentId().startsWith("000")){
            log.info("Matched Condition. Suppressing File for Diageo");
            return false;
        }

        return true;
    }
}

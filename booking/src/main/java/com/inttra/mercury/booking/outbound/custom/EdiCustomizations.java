package com.inttra.mercury.booking.outbound.custom;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@NoArgsConstructor
/*  KN CustomizationRules
*   Apply the following Customization Rules if Carrier is MSCU or NCLU
*   ==================================================================
*   1. if Carrier is MSCU AND PO is not empty AND SI is not empty AND BN is not blank AND SR does not match BN, OB file is not generated
*   2. if Carrier is NCLU remove PO number in OB file
*      else Remove all existing SI's and Replace SI with PO
*
*   New Rule for All Carriers
*   =========================
*   After above rules are applied, remove all Carrier FF & SI (if any still exist)
*/
public class EdiCustomizations {

    public static final String MSCU = "MSCU";
    public static final String NCLU = "NCLU";
    public static final String SUFFIX = "_01";

    //KN Customization for IFTMBC OUT
    public boolean kuehneNagelCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
        List<BCReference> references = confirmPendingMessage.getReferences();

        if (references != null && !references.isEmpty()) {

            List<BCReference> purchaseOrderNumbers = getReferences(references, BCReferenceType.PurchaseOrderNumber);
            List<BCReference> shipperReferenceNumbers = getReferences(references, BCReferenceType.ShipperReferenceNumber);
            String bookingNumber = getReferenceValue(references, BCReferenceType.BookingNumber);
            String shipmentID = getReferenceValue(references, BCReferenceType.ShipmentID);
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
            //KN does not need Carrier FF & SI to be sent to them
            removeCarrierFFAndSIIfPresent(references, customerReferernces);
            confirmPendingMessage.setReferences(references);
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

    private List<BCReference> getReferences(List<BCReference> references, BCReferenceType bcReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(bcReferenceType))
                .collect(Collectors.toList());

    }

    private String getReferenceValue(List<BCReference> references, BCReferenceType bcReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(bcReferenceType))
                .map(BCReference::getReferenceValue)
                .findFirst()
                .orElse(null);

    }

    private String getCustomerReferenceValue(List<BRReference> references, BRReferenceType bcReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(bcReferenceType))
                .map(BRReference::getReferenceValue)
                .findFirst()
                .orElse(null);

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
            List<BCReference> purchaseOrderNumbers = getReferences(references, BCReferenceType.PurchaseOrderNumber);
            references.removeIf(f -> f.getReferenceType() == BCReferenceType.PurchaseOrderNumber);

            if (purchaseOrderNumbers != null && !purchaseOrderNumbers.isEmpty()) {
                purchaseOrderNumbers.forEach(ref -> {
                    ref.setReferenceType(BCReferenceType.ShipperReferenceNumber);
                });
                references.addAll(purchaseOrderNumbers);
            }
        }
    }
    private void removeCarrierFFAndSIIfPresent(List<BCReference> allReferences, List<BRReference> customerRefererences) {
        if (customerRefererences != null & !customerRefererences.isEmpty()) {
            String ffNumber = getCustomerReferenceValue(customerRefererences, BRReferenceType.FreightForwarderRefNumber);
            String srNumber = getCustomerReferenceValue(customerRefererences, BRReferenceType.ShipperReferenceNumber);
            if (!Strings.isNullOrEmpty(ffNumber)) {
                allReferences.removeIf(f -> f.getReferenceType() == BCReferenceType.FreightForwarderRefNumber && !f.getReferenceValue().equals(ffNumber));
            } else {
                allReferences.removeIf(f -> f.getReferenceType() == BCReferenceType.FreightForwarderRefNumber);
            }

            if (!Strings.isNullOrEmpty(srNumber)) {
                allReferences.removeIf(f -> f.getReferenceType() == BCReferenceType.ShipperReferenceNumber && !f.getReferenceValue().equals(srNumber));
            } else {
                allReferences.removeIf(f -> f.getReferenceType() == BCReferenceType.ShipperReferenceNumber);
            }
        }
    }
}

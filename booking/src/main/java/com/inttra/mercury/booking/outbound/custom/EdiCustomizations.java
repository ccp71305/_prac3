package com.inttra.mercury.booking.outbound.custom;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.custom.model.HeinekenCustomization;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

@Slf4j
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
    private static final String CUSTOMIZATION_HEINEKEN_YAML = "customization/heineken.yaml";
    private HashMap<String, List<HeinekenCustomization>> heinekenCustomizationData;

    EdiCustomizations(){
        heinekenCustomizationData = loadHeinekenData();
    }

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
        sendOneCutOffDate(contract);
        if (contract.getBookingStateValue().isCarrierStatus()
                && StringUtils.isNotBlank(contract.getShipmentId())
                && contract.getShipmentId().startsWith("000")){
            log.info("Matched Condition. Suppressing File for Diageo");
            return false;
        }

        return true;
    }

    /**
     * Heinekens Carrier confirmations are customized to send the address
     * from NAD+TR (equipment haulage full drop off party) in the LOC+9 segment (main carriage)
     *
     * @param contract
     * @param carrierSCAC - unused
     * @param customizedCarrierScacs - unused
     * @param customerReferernces - unused
     * @return
     */
    public boolean heinekenCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {

        if (BookingState.PENDING.equals(contract.getBookingStateValue())) {
            log.info("Matched Condition. Suppressing File for Heineken");
            return false;
        }

        if (heinekenCustomizationData != null && heinekenCustomizationData.size() > 0) {

            contract.calcTrasnportLegs().stream()
                    .map(TransportLeg::getStartLocation)
                    .forEach(location -> location.setCountry(null));

            Optional<TransactionParty> carrier = contract.getTransactionParties().stream().filter(p -> p.calcPartyRole().equals(PartyRole.Carrier)).findFirst();

            Optional<TransactionParty> fullDropOffParty = contract.calcEquipment().stream()
                    .map(Equipment::getHaulage)
                    .map(EquipmentHaulage::getPoints)
                    .flatMap(Collection::stream)
                    .map(HaulagePoint::getHaulageParty)
                    .filter(p -> p.calcPartyRole().equals(PartyRole.FullDropOFF))
                    .findFirst();

            if (carrier.isPresent() && fullDropOffParty.isPresent()) {

                TransactionParty fullDropOff = fullDropOffParty.get();
                String carrierSentAddress = getCarrierSentAddress(fullDropOff);

                String carrierScacOnConfirm = StringUtils.isNotBlank(carrier.get().getPartyAlias()) ? carrier.get().getPartyAlias() : carrier.get().getPartyResolvedAlias();
                List<HeinekenCustomization> carrierData = heinekenCustomizationData.get(carrierScacOnConfirm);

                if (carrierData != null && !carrierData.isEmpty()) {

                        HeinekenCustomization heinekenCustomization = null;
                        String inttraCode, inttraAddress;
                        if (StringUtils.isNotBlank(fullDropOff.getPassThroughCode())) {

                            //this may return multiple results. eg 3811 and 42184 for CMDU
                            List<HeinekenCustomization> passThroughCodeMatches = carrierData.stream()
                                    .filter(c -> StringUtils.isNotBlank(c.getCarrierNADCodeToInttra())
                                            && c.getCarrierNADCodeToInttra().equalsIgnoreCase(fullDropOff.getPassThroughCode()))
                                    .collect(Collectors.toList());

                            if(passThroughCodeMatches!=null && !passThroughCodeMatches.isEmpty()){
                                /**more than 1 result for the pass through code was found - hence equate with the carrier sent address
                                to get the correct value**/
                                if(passThroughCodeMatches.size()>1 && StringUtils.isNotBlank(carrierSentAddress)) {
                                    String finalCarrierSentAddress = carrierSentAddress;
                                    heinekenCustomization = passThroughCodeMatches.stream()
                                            .filter(m -> StringUtils.isNotBlank(m.getCarrierNADAddressToInttra())
                                    && finalCarrierSentAddress.equalsIgnoreCase(m.getCarrierNADAddressToInttra()))
                                            .findFirst().orElse(null);

                                }else{
                                    //direct single match found
                                    heinekenCustomization = passThroughCodeMatches.get(0);
                                }
                            }else{
                                //when pass-through code cannot be resolved, match with address.
                                heinekenCustomization = carrierAddressMatch(carrierData, heinekenCustomization, carrierSentAddress);
                            }
                        } else {

                            heinekenCustomization = carrierAddressMatch(carrierData, heinekenCustomization, carrierSentAddress);
                        }

                        if (heinekenCustomization != null) {
                            inttraCode = heinekenCustomization.getInttraCodeToHeineken();
                            inttraAddress = StringUtils.isNotBlank(carrierSentAddress)
                                    ? carrierSentAddress
                                    : heinekenCustomization.getInttraAddressToHeineken();
                            inttraAddress = inttraAddress.length() > 70 ? trimAddress(inttraAddress) : inttraAddress;
                            setCountryForHeineken(contract, inttraCode, inttraAddress, TransportStageType.PreCarriage);
                            setCountryForHeineken(contract, inttraCode, inttraAddress, TransportStageType.MainCarriage);
                        }
                        else{
                            log.info("No heineken customization was resolved--sending nad+tr in loc+9:"+carrierSentAddress);
                            setLocationForNonMappedCarriers(contract, carrierSentAddress);
                        }
                }else{
                    log.info("No mapping for the carrier--sending nad+tr in loc+9:"+carrierSentAddress);
                    setLocationForNonMappedCarriers(contract, carrierSentAddress);
                }
            }
        }
        return true;
    }

    /**
     * Currently requested by heineken, this customization does the below:
     * •	If closing date time is provided in any of the main carriage legs start location, it will be mapped to OB as is.
     * •	If the closing date time is not provided in any of the main carriage legs start location,
     * but Closing date type haulage date is provided in the full drop off party haulage point,
     * this will be mapped to closing date of first main carriage leg start location.
     * •	If the closing date time is provided in any of the main carriage legs start location
     * and Closing date type haulage date is also provided in the full drop off party haulage point,
     * the closing date time provided the main carriage legs start location will be mapped to OB as is.
     * •	If the closing date time is not provided in any of the main carriage legs start
     * location and the Closing date type haulage date is also not provided in the full drop off party haulage point,
     * ob will not have a closing date in the main carriage legs .
     * @param contract
     * @param carrierSCAC
     * @param customizedCarrierScacs
     * @param customerReferernces
     */
    public static boolean closingDateCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {

        LocationDate closingDate = null;
        //check if closing date exists in atleast one main carriage start location
        for(TransportLeg leg : contract.calcTrasnportLegs()){
           if( leg.getStage() == TransportStageType.MainCarriage
                   && leg.getStartLocation() != null
                   && leg.getStartLocation().getLocationDates() != null){
                closingDate = leg.getStartLocation().getLocationDates()
                       .stream().filter(dt->dt.getType() == LocationDateType.ClosingDate).findAny().orElse(null);
           }
        }

        //if closing date doesn't exist in even one main carriages' start location, check for closing date from haulage full drop off party.
        //get the first occurrence of closing date if multiple equipment exist with different full drop off party and closing dates.
        if(closingDate == null){
            String haulageClosingDate = null;
            DateFormat haulageDateFormat = null;
            for(Equipment equipment: contract.calcEquipment()){
                if(equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null
                        && !equipment.getHaulage().getPoints().isEmpty()){
                    for(HaulagePoint point : equipment.getHaulage().getPoints()){
                        if(point.getHaulageParty() != null
                                && point.getHaulageParty().calcPartyRole()==PartyRole.FullDropOFF &&
                        point.getDates() != null && !point.getDates().isEmpty()){

                            for(HaulageDate hDate : point.getDates()){
                                if(hDate.getDateType() != null && hDate.getDateType()== HaulageDateType.ClosingDate
                                        && StringUtils.isNotBlank(hDate.getDateValue()) && hDate.getDateFormat() != null){
                                    haulageClosingDate = hDate.getDateValue();
                                    haulageDateFormat = hDate.getDateFormat();
                                    break;
                                }
                            }

                        }
                        if(haulageClosingDate != null && haulageDateFormat != null){
                            break;
                        }
                    }

                }
                if(haulageClosingDate != null && haulageDateFormat != null){
                    break;
                }
            }

            if(haulageClosingDate != null && haulageDateFormat!= null){

                LocationDate lDate= new LocationDate(LocationDateType.ClosingDate,haulageClosingDate,haulageDateFormat);
                List<LocationDate> lDates = new ArrayList<>();
                lDates.add(lDate);
                contract.calcTrasnportLegs().stream()
                        .filter(l -> l.getStage().equals(TransportStageType.MainCarriage))
                        .map(TransportLeg::getStartLocation)
                        .findFirst().ifPresent(
                                stLoc -> {
                                    if (stLoc.getLocationDates() != null) {
                                        stLoc.getLocationDates().add(lDate);
                                    } else {
                                        stLoc.setLocationDates(lDates);
                                    }
                                });

            }
        }

        log.info("Closing date in MC after customization : "+ contract.calcTrasnportLegs().stream()
                .filter(l -> l.getStage().equals(TransportStageType.MainCarriage))
                .map(TransportLeg::getStartLocation)
                .findFirst().orElse(null));

        return true;
    }

    private void setLocationForNonMappedCarriers(Contract contract, String carrierSentAddress) {
        if(null!= carrierSentAddress){
            carrierSentAddress = carrierSentAddress.length() > 70 ? trimAddress(carrierSentAddress) : carrierSentAddress;
            setCountryForHeinekenWhenNoMatch(contract, carrierSentAddress, TransportStageType.PreCarriage);
            setCountryForHeinekenWhenNoMatch(contract, carrierSentAddress, TransportStageType.MainCarriage);
        }
    }

    private static HeinekenCustomization carrierAddressMatch(List<HeinekenCustomization> carrierData, HeinekenCustomization heinekenCustomization, String carrierSentAddress) {
       log.info("---Going to match carrierSentAddress---"+carrierSentAddress);
        if (StringUtils.isNotBlank(carrierSentAddress)) {
            heinekenCustomization = carrierData.stream()
                    .filter(c -> StringUtils.isNotBlank(c.getCarrierNADAddressToInttra())
                            && c.getCarrierNADAddressToInttra().equalsIgnoreCase(carrierSentAddress))
                    .findFirst()
                    .orElse(null);
        }
        return heinekenCustomization;
    }

    private static String trimAddress(String inttraAddress) {
        log.info("---Trimming the address since its more than 70 characters--");
        return inttraAddress.substring(0, 70);
    }

    private void setCountryForHeineken(Contract contract, String inttraCode, String inttraAddress, TransportStageType transportStageType) {
        contract.calcTrasnportLegs().stream()
                .filter(l -> l.getStage().equals(transportStageType))
                .map(TransportLeg::getStartLocation)
                .findFirst().ifPresent(
                s -> s.setCountry(Country.builder()
                        .countryCodeValue(inttraCode)
                        .countryName(inttraAddress)
                        .build()));
    }

    private void setCountryForHeinekenWhenNoMatch(Contract contract, String inttraAddress, TransportStageType transportStageType) {
        contract.calcTrasnportLegs().stream()
                .filter(l -> l.getStage().equals(transportStageType))
                .map(TransportLeg::getStartLocation)
                .findFirst().ifPresent(
                        s -> s.setCountry(Country.builder()
                                .countryName(inttraAddress)
                                .build()));
    }

    private String getCarrierSentAddress(TransactionParty fullDropOff) {
        StringBuilder carrierSentAddress = new StringBuilder();

        if(StringUtils.isNotBlank(fullDropOff.getPartyName1())) {
            carrierSentAddress.append(fullDropOff.getPartyName1());
        }

        if(fullDropOff.getAddress() != null) {
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getUnstructuredAddress01());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getUnstructuredAddress02());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getUnstructuredAddress03());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getUnstructuredAddress04());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getStreet01());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getStreet02());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getCity());
            appendAddressLine(carrierSentAddress, fullDropOff.getAddress().getPostalCode());
        }

        return carrierSentAddress.toString().trim();
        //return address.length() > 70 ? address.substring(0, 70) : address;
    }

    private void appendAddressLine(StringBuilder carrierSentAddress, String addressLine) {
        if (StringUtils.isNotBlank(addressLine)) {
            carrierSentAddress.append(" ");
            carrierSentAddress.append(addressLine);
        }
    }


    private HashMap<String, List<HeinekenCustomization>> loadHeinekenData() {
        try {
            ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
            return objectMapper.readValue(getResourceAsString(), new TypeReference<HashMap<String, List<HeinekenCustomization>>>() {
            });
        } catch (IOException ioException) {
            log.error("Error in loading Heineken Customization Data", ioException);
        }
        return null;
    }

    private String getResourceAsString() throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(EdiCustomizations.CUSTOMIZATION_HEINEKEN_YAML);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public boolean dariGoldCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        BookingState bookingState = contract.getBookingStateValue();

        if (bookingState.isCarrierStatus()) {
            boolean splitTransaction = contract.calcTransactionReferences().stream()
                    .anyMatch(ref -> BCReferenceType.CarrierSourceBookingNumber.name().equals(ref.calcReferenceType())
                            && StringUtils.isNotBlank(ref.getReferenceValue()));
            if (contract.isSplit() || splitTransaction) {
                return false;
            } else {
                if (bookingState.isActive()) {
                    ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                    mainCarriageCustomizationForDariGold(confirmPendingMessage);
                } else {
                    DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                    if (BookingState.REPLACE.equals(bookingState)) {
                        declineReplaceMessage.setSplit(true);
                    }
                }
            }
        }

        return true;
    }

    private void mainCarriageCustomizationForDariGold(ConfirmPendingMessage confirmPendingMessage) {
        List<Leg> transportLegs = confirmPendingMessage.getTransportLegs();
        if (confirmPendingMessage.getTransportLegs() != null) {
            List<Leg> mainCarriages = getLegsByType(transportLegs, TransportStageType.MainCarriage);

            if (mainCarriages.size() > 1) {
                Leg fistMainLeg = mainCarriages.get(0);
                TransportLeg lastLeg = mainCarriages.get(mainCarriages.size() - 1);
                fistMainLeg.setEndLocation(lastLeg.getEndLocation());

                List<Leg> legs = new ArrayList<>();
                List<Leg> preCarriages = getLegsByType(transportLegs, TransportStageType.PreCarriage);
                List<Leg> onCarriages = getLegsByType(transportLegs, TransportStageType.OnCarriage);

                if (preCarriages.size() > 0) {
                    legs.addAll(preCarriages);
                }

                legs.add(fistMainLeg);

                if (onCarriages.size() > 0) {
                    legs.addAll(onCarriages);
                }

                confirmPendingMessage.setTransportLegs(legs);
            }
        }
    }

    private List<Leg> getLegsByType(List<Leg> transportLegs, TransportStageType stageType) {
        return transportLegs.stream()
                .filter(l -> stageType.equals(l.getStage()))
                .collect(Collectors.toList());
    }

    private Optional<Leg> getFirstMaritimeOrInLandWaterLeg(List<Leg> transportLegs) {
        return transportLegs.stream()
                .filter(l -> TransportModeType.MaritimeTransport == l.getMode() ||
                        TransportModeType.InlandWaterTransport == l.getMode() ||
                        TransportModeType.InLandWaterTransport == l.getMode()).findFirst();
    }

    private Optional<Leg> getLastMaritimeOrInLandWaterLeg(List<Leg> transportLegs) {
        return transportLegs.stream()
                .filter(l -> TransportModeType.MaritimeTransport == l.getMode() ||
                        TransportModeType.InlandWaterTransport == l.getMode() ||
                        TransportModeType.InLandWaterTransport == l.getMode()).reduce((first, second) -> second);
    }

    private int getMaritimeOrInLandWaterLegsCount(List<Leg> transportLegs) {
        return (int) transportLegs.stream()
                .filter(l -> TransportModeType.MaritimeTransport == l.getMode() ||
                        TransportModeType.InlandWaterTransport == l.getMode() ||
                        TransportModeType.InLandWaterTransport == l.getMode()).count();
    }

    //Diageo Customization for IFTMBC OUT for EDI DIAGEOSAS
    public boolean diageoOBConfirmSuppress(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        sendOneCutOffDate(contract);
        if (contract.getBookingStateValue().isCarrierStatus() &&
            (StringUtils.isBlank(contract.getShipmentId()) || !contract.getShipmentId().startsWith("000"))) {
            log.info("Matched 'DIAGEOSAS' Customization Condition. \nSuppressing OB Confirm file as Shipment Id =" +(StringUtils.isBlank(contract.getShipmentId())?" is blank or null":contract.getShipmentId()));
            return false;
        }
        return true;
    }

    public void sendOneCutOffDate(Contract contract) {
        if (contract.getBookingStateValue().isCarrierStatus() && contract.getBookingStateValue().isActive()) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            List<Leg> transportLegs = confirmPendingMessage.getTransportLegs();
            boolean isFirstClosingDate = false;

            if (transportLegs != null && transportLegs.size() > 0) {
                for (Leg leg : transportLegs) {
                    isFirstClosingDate = removeClosingDate(isFirstClosingDate, leg);
                }
            }
        }
    }

    private boolean removeClosingDate(boolean isFirstClosingDate, Leg leg) {
        try {
            if (leg.getStartLocation() != null) {
                List<LocationDate> locationDates = new ArrayList<>(leg.getStartLocation().getLocationDates());
                Iterator<LocationDate> i = locationDates.iterator();
                LocationDate locationdate;
                while (i.hasNext()) {
                    locationdate = i.next();
                    if (checkDateType(locationdate)) {
                        if (checkTransportMode(leg) && !isFirstClosingDate) {
                            isFirstClosingDate = true;
                        } else {
                            i.remove();
                        }
                    }
                }
                leg.getStartLocation().setLocationDates(locationDates);
            }
        } catch (Exception ex) {
            log.error("Error in removing Closing date", ex);
        }
        return isFirstClosingDate;
    }

    private boolean checkDateType(LocationDate locationdate) {
        return LocationDateType.ClosingDate.equals(locationdate.getType())
                || LocationDateType.LatestDeliveryDate.equals(locationdate.getType());
    }

    private boolean checkTransportMode(Leg leg) {
        return TransportModeType.MaritimeTransport.equals(leg.getMode())
                || TransportModeType.InLandWaterTransport.equals(leg.getMode())
                || TransportModeType.InlandWaterTransport.equals(leg.getMode());
    }

    public boolean performTransportCustomizations(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        mergeMaritimeAndInLandWaterLegsToSingleMainCarriage(contract);
        return true;
    }

    public boolean convertToConfirm(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        if (contract.getBookingStateValue() != null
                && contract.getBookingStateValue().isCarrierStatus()) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            if(BookingResponseType.ConditionallyAccepted == confirmPendingMessage.getBookingResponseType()){
                confirmPendingMessage.setBookingResponseType(BookingResponseType.Accepted);
                log.info(" booking response type change : "+confirmPendingMessage.getBookingResponseType());
            }
        }
        return true;
    }

    private void mergeMaritimeAndInLandWaterLegsToSingleMainCarriage(Contract contract) {
        if (contract.getBookingStateValue().isCarrierStatus()) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            List<Leg> transportLegs = confirmPendingMessage.getTransportLegs();
            log.info("Bayer transport before customization : "+JsonSupport.toJson(transportLegs));
            Optional<Leg> firstMaritimeOrInLandWaterLeg = getFirstMaritimeOrInLandWaterLeg(transportLegs);
            Optional<Leg> lastMaritimeOrInLandWaterLeg = getLastMaritimeOrInLandWaterLeg(transportLegs);
            int maritimeOrInLandWaterLegCount = getMaritimeOrInLandWaterLegsCount(transportLegs);
            confirmPendingMessage.setTransportLegs(new ArrayList<>());
            Leg mainCarriage = null;
            if (firstMaritimeOrInLandWaterLeg.isPresent()) {
                mainCarriage = firstMaritimeOrInLandWaterLeg.get();
                mainCarriage.setStage(TransportStageType.MainCarriage);
            }

            if(maritimeOrInLandWaterLegCount > 1 && lastMaritimeOrInLandWaterLeg.isPresent()) {
                Leg lastOceanLeg = lastMaritimeOrInLandWaterLeg.get();
                mainCarriage.setEndLocation(lastOceanLeg.getEndLocation());
            }

            if (mainCarriage != null) {
                confirmPendingMessage.getTransportLegs().add(mainCarriage);
            }

            log.info("Bayer transport after customization : "+JsonSupport.toJson(confirmPendingMessage.getTransportLegs()));
        }
    }

    /**
     * Currently not used
     * @param contract
     * @param carrierSCAC
     * @param customizedCarrierScacs
     * @param customerReferernces
     * @return
     */
    public boolean transportLegCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {
        switch (contract.getBookingStateValue()) {
            case REQUEST :
            case AMEND :
            case CANCEL :
            BookingRequestContract bookingRequestContract = (BookingRequestContract) contract;
            List<Leg> transportLegs = bookingRequestContract.getTransportLegs();
            if (transportLegs != null && !transportLegs.isEmpty()) {
                //get the total number of main carriages
                long totalMainCarriageCount = transportLegs.stream()
                        .filter(leg -> leg.getStage() == TransportStageType.MainCarriage)
                        .count();

                //logic needs to be applied only if total number of main carriages is more than 2
                if (totalMainCarriageCount > 2) {
                    log.info("Transport before customization : " + JsonSupport.toJson(transportLegs));
                    int counter = 1;//used to count the main carriages
                    List<Leg> toBeRemovedMC = new ArrayList<>();
                    for (Leg leg : transportLegs) {
                        if (leg.getStage() != null && leg.getStage() == TransportStageType.MainCarriage) {
                            if (counter > 1 && counter < totalMainCarriageCount) {
                                //main carriages between first and last
                                toBeRemovedMC.add(leg);
                            } else if (counter >= totalMainCarriageCount) {
                                //stop iterating once the last main carriage is encountered
                                break;
                            }
                            //increment counter each time main carriage is encountered
                            counter++;
                        }

                    }
                    //remove main carriages between first and last
                    transportLegs.removeAll(toBeRemovedMC);
                    bookingRequestContract.setTransportLegs(transportLegs);
                    log.info("Transport after customization : "+JsonSupport.toJson(contract.calcTrasnportLegs()));
                }
            }
            break;
            default:
                break;

        }

        return true;
    }

    /**
     *
     * Customization logic :
     *if there is more than one main carriage present, then the end location from the
     * last main carriage is set into the first main carriage.
     * Vessel/voyage and other details from the first main carriage is retained
     */

    public boolean mainCarriageCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {

        switch (contract.getBookingStateValue()) {
            case REQUEST:
            case AMEND:
            case CANCEL:
                BookingRequestContract bookingRequestContract = (BookingRequestContract) contract;
                List<Leg> transportLegs = bookingRequestContract.getTransportLegs();
                if (bookingRequestContract.getTransportLegs() != null) {
                    List<Leg> mainCarriages = getLegsByType(transportLegs, TransportStageType.MainCarriage);

                    if (mainCarriages.size() > 1) {
                        Leg fistMainLeg = mainCarriages.get(0);
                        TransportLeg lastMainLeg = mainCarriages.get(mainCarriages.size() - 1);
                        fistMainLeg.setEndLocation(lastMainLeg.getEndLocation());

                        List<Leg> legs = new ArrayList<>();
                        List<Leg> preCarriages = getLegsByType(transportLegs, TransportStageType.PreCarriage);
                        List<Leg> onCarriages = getLegsByType(transportLegs, TransportStageType.OnCarriage);

                        if (preCarriages.size() > 0) {
                            legs.addAll(preCarriages);
                        }

                        legs.add(fistMainLeg);

                        if (onCarriages.size() > 0) {
                            legs.addAll(onCarriages);
                        }

                        bookingRequestContract.setTransportLegs(legs);
                    }
                }
        }
        return true;
    }

    public boolean bookingOfficeCustomization(Contract contract, String carrierSCAC, List<String> customizedCarrierScacs, List<BRReference> customerReferernces) {

        switch (contract.getBookingStateValue()) {
            case REQUEST:
            case AMEND:
            case CANCEL:
                BookingRequestContract bookingRequestContract = (BookingRequestContract) contract;

                if (bookingRequestContract.getTransactionLocations() != null) {
                    Location bookingOffice = bookingRequestContract.getTransactionLocations()
                            .stream().filter(location->location.getLocationType() == LocationType.BookingOffice)
                            .findAny().orElse(null);

                    if (null == bookingOffice ||
                            !(bookingOffice.getIdentifierType()==LocationIdentifierType.UNLOC
                                    && bookingOffice.getIdentifierValue().equals("GBLIB"))) {
                        bookingRequestContract.getTransactionLocations()
                                .removeIf(location->location.getLocationType() == LocationType.BookingOffice);
                        bookingOffice = new Location();
                        bookingOffice.setLocationType(LocationType.BookingOffice);
                        bookingOffice.setIdentifierType(LocationIdentifierType.UNLOC);
                        bookingOffice.setIdentifierValue("GBLIB");
                        bookingOffice.setCity("Liverpool Bay Terminal");
                        bookingOffice.setCountry(Country.builder().countryCodeType(CountryCodeType.ISO)
                                .countryCodeValue("GB").countryName("UNITED KINGDOM").build());
                        bookingRequestContract.getTransactionLocations().add(bookingOffice);
                    }
                }
        }
        return true;
    }

}

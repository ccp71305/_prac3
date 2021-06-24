package com.inttra.mercury.booking.outbound.email.subject;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MetaData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Slf4j
public class ErrorEmailSubjectGenerator {

    public static final String INTTRA_BOOKING_2_0_ERROR = "INTTRA Booking 2.0 Error";

    public String generateCustomerValidateEmailSubject(Contract contract) {
        String subjectLine = INTTRA_BOOKING_2_0_ERROR;
        if (contract == null) {
            return subjectLine;
        }
        if (contract.getShipmentId() != null) {
            subjectLine += " " + contract.getShipmentId();
        } else {
            log.error("Shipment Id is missing in subject line: InttraReference={}" , contract.getInttraReference());
        }
        return subjectLine;
    }

    public String generateCarrierValidateEmailSubject(Contract contract) {
        String subjectLine = INTTRA_BOOKING_2_0_ERROR;
        if (contract == null) {
            return subjectLine;
        }

        if (!StringUtils.isBlank(contract.getCarrierReferenceNumber())) {
            subjectLine += " Carrier Booking Number: " + contract.getCarrierReferenceNumber();
        }

        if (!StringUtils.isBlank(contract.getInttraReference())) {
            subjectLine += " INTTRA Reference Number: " + contract.getInttraReference();
        }

        String portOfLoad = getMainCarriagePortOfLoad(contract);
        if (portOfLoad != null) {
            subjectLine += " POL: " + portOfLoad;
        }
        return subjectLine;
    }

    public String generateInternalSubject(Contract contract) {
        String subjectLine = generateCarrierValidateEmailSubject(contract);

        // append
        if (contract != null && contract.getCarrier() != null && contract.getCarrier().getPartyScac() != null) {
            subjectLine += ("; " + contract.getCarrier().getPartyScac());
        }
        
        subjectLine += "; Internal Email";
        return subjectLine;
    }

    private String getMainCarriagePortOfLoad(Contract contract) {
        try {
            List<Leg> legs;
            if (contract.getBookingStateValue().isCarrierStatus()) {
                legs = ((ConfirmPendingMessage) contract).getTransportLegs();
            } else {
                legs = ((BookingRequestContract) contract).getTransportLegs();
            }

            return legs.stream()
                .filter(l -> l.getStage() == TransportStageType.MainCarriage)
                .findFirst()
                .map(l -> {
                    Location startLocation = l.getStartLocation();
                    if (startLocation.getIdentifierValue() != null) {
                        return startLocation.getIdentifierValue();
                    }
                    return (startLocation.getCity().length() > 35) ? startLocation.getCity().substring(0, 35) : startLocation.getCity();
                }).orElse(null);
        } catch (Exception e) {
            //eat it.
        }
        return null;
    }

    public String generateSubjectWithFileName(MetaData metaData){
        String subjectLine = INTTRA_BOOKING_2_0_ERROR;
        String originalPickupFileName = metaData.getProjections().get(MetaData.Projection.ORIGINAL_FILENAME);
        if(StringUtils.isNotBlank(originalPickupFileName)) {
            subjectLine += " File Name: " + originalPickupFileName;
        }

        return  subjectLine;
    }
}

package com.inttra.mercury.booking.outbound.email.subject;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Slf4j
public class ErrorEmailSubjectGenerator {
    private static final String errorSubjectLine = "INTTRA Booking 2.0 Error";
    private static final String warningSubjectLine = "INTTRA Booking 2.0 Warning";

    public String generateCustomerValidateEmailSubject(Contract contract, ValidationTypeForEmail validationTypeForEmail) {
        String subjectLine;
        if (validationTypeForEmail == ValidationTypeForEmail.warningOnly) {
            subjectLine = warningSubjectLine;
        } else {
            subjectLine = errorSubjectLine;
        }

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

    public String generateCarrierValidateEmailSubject(Contract contract, ValidationTypeForEmail validationTypeForEmail) {
        String subjectLine;
        if (validationTypeForEmail == ValidationTypeForEmail.warningOnly) {
            subjectLine = warningSubjectLine;
        } else {
            subjectLine = errorSubjectLine;
        }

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

    public String generateInternalSubject(Contract contract, ValidationTypeForEmail validationTypeForEmail) {
        String subjectLine = generateCarrierValidateEmailSubject(contract, validationTypeForEmail);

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

}

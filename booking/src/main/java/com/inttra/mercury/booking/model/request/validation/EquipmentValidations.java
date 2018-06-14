package com.inttra.mercury.booking.model.request.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang.StringUtils;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private ReferenceDataService referenceDataService;

    private static final String ERROR_215171 = "215171";
    private static final String ERROR_200800 = "200800";
    private static final String ERROR_200801 = "200801";
    private static final String ERROR_200663 = "200663";

    private static final Set<String> validHaulagePartyRoleSet =
            new HashSet<>(Arrays.asList(PartyRole.EmptyPickUp.toString(),
                            PartyRole.ReeferSubcontractor.toString(),
                            PartyRole.ShipToDoor.toString(),
                            PartyRole.ShipFromDoor.toString(),
                            PartyRole.IntermediateStopOff.toString()));

    private static final Set<String> validHaulageDateSet =
            new HashSet<>(Arrays.asList(HaulageDateType.EmptyPositioningDate.toString(),
                    HaulageDateType.FullPickUpDateTime.toString(),
                    HaulageDateType.EstimatedDoorDeliveryDate.toString(),
                    HaulageDateType.EmptyPickupDate.toString(),
                    HaulageDateType.RequestedPositionDateAtStopOff.toString()));

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public List<ValidationError> executeEquipmentValidations(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        List<Equipment> equipmentList = bookingRequestContract.calcEquipment();

        for (int i = 0; i < equipmentList.size(); i++) {
            Equipment equipment = equipmentList.get(i);

            if(equipment != null) {
                String equipmentSizeCode = getEquipmentSizeCodeValue(equipment);
                if(!referenceDataService.getContainerGroupType(equipmentSizeCode).isPresent()) {
                     errors.add(ValidationError.builder(messages, ERROR_215171)
                        .identifierValue(equipmentSizeCode)
                        .actualLength(i + 1).build());
                }
            }

            if (equipment.getCount() == null) {
                errors.add(ValidationError.builder(messages, ERROR_200801)
                        .identifierValue(equipment.getIdentifierValue() != null ? equipment.getIdentifierValue() : "")
                        .actualLength(i + 1)
                        .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                        .build());
            }

            if (StringUtils.isNotEmpty(equipment.getIdentifierValue())) {

                if (equipment.getCount() != null && equipment.getCount() != 1) {
                    errors.add(ValidationError.builder(messages, ERROR_200800)
                            .identifierValue(equipment.getIdentifierValue())
                            .actualLength(i + 1)
                            .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                }
            }

            // Haulage validations
            if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {

                for (HaulagePoint haulagePoint : equipment.getHaulage().getPoints()) {

                    // Haulage Party Validations
                    TransactionParty haulageParty = haulagePoint.getHaulageParty();

                    if (haulageParty != null && haulageParty.getContacts() != null
                            && haulageParty.getPartyRole() != null && validHaulagePartyRoleSet.contains(haulageParty.getPartyRole())) {

                        for (Contact contact : haulageParty.getContacts()) {
                            if (contact.getContactType().equals(ContactType.InformationContact)) {
                                boolean contactDetailsExist = false;
                                // either of Phone, fax, Email exist
                                contactDetailsExist = (!(contact.getEmails() == null || contact.getEmails().isEmpty())
                                        || !(contact.getFaxes() == null || contact.getFaxes().isEmpty())
                                        || !(contact.getPhones() == null || contact.getPhones().isEmpty()));

                                if (StringUtils.isEmpty(contact.getName())
                                        && contactDetailsExist) {
                                    errors.add(ValidationError.builder(messages, ERROR_200663)
                                            .partyRole(haulageParty.getPartyRole())
                                            //TODO: getPartyRole().getDescription - when PartyRole becomes Enum
                                            .build());
                                }
                            }
                        }
                    }

                    // Haulage Date Validations
                    for (HaulageDate haulageDate : haulagePoint.getDates()) {

                        if (haulageDate.getHaulageDateType() != null
                                && validHaulageDateSet.contains(haulageDate.getHaulageDateType())) {
                            //checkTimeComponent
                        }
                    }
                }
            }
        }
        return errors;
    }

    private String getEquipmentSizeCodeValue(Equipment equipment){
        return equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "";
    }

    // check Equipment Positioning Time Component
    private void checkTimeComponent(HaulagePoint haulagePoint, HaulageDate haulageDate, Equipment equipment, List<ValidationError> errors) {

        DateFormat haulageDateFormat;
        String haulageDateValue;

        haulageDateFormat = haulageDate.getDateFormat();
        haulageDateValue = haulageDate.getDateValue();

        if (haulageDateFormat != null && haulageDateValue != null
                && !isValidDateTimeFormat(haulageDateFormat.toString(), haulageDateValue)) {

            errors.add(ValidationError.builder(messages, ERROR_200801)
                 //   .locationDateType(haulageDate.getHaulageDateType())
                    .identifierValue(equipment.getIdentifierValue() != null ? equipment.getIdentifierValue() : "")
                  //  .actualLength(i + 1)
                    .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                    .build());
        }
    }

    private boolean isValidDateTimeFormat(String format, String value) {
        String parsedValue = null;
        if (format.equals("CCYYMMDDHHMM")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmm")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        if (format.equals("CCYYMMDDHHMMSS")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmmss")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        if (format.equals("CCYYMMDD")) {
            try {
                parsedValue = LocalDate.parse(value, DateTimeFormatter.ofPattern("uuuuMMdd")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        return parsedValue != null;
    }
}

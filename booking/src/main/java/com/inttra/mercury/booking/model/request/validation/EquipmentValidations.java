package com.inttra.mercury.booking.model.request.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.common.validation.TemperatureFormatValidationAndConversion;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.apache.commons.lang3.StringUtils.isBlank;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");
    public static final String ARRANGEMENT = "arrangement";
    private ReferenceDataService referenceDataService;
    private ValidationHelper validationHelper;

    private static final String ERROR_215171 = "215171";
    private static final String ERROR_200800 = "200800";
    private static final String ERROR_200801 = "200801";
    private static final String ERROR_200663 = "200663";
    private static final String ERROR_215285 = "215285";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_200614 = "200614";
    private static final String ERROR_200615 = "200615";
    private static final String ERROR_215235 = "215235";
    private static final String ERROR_200616 = "200616";
    private static final String ERROR_215184 = "215184";
    private static final String ERROR_215332 = "215332";
    private static final String ERROR_221108 = "221108";
    private static final String ERROR_997019 = "997019";
    private static final String ERROR_997020 = "997020";

    private static final String ERROR_997009 = "997009";

    private static final String REEFER = "Reefer";
    private static final String HYBRID = "Hybrid";

    private static final Set<String> validHaulagePartyRoleSet =
            new HashSet<>(Arrays.asList(PartyRole.EmptyPickUp.toString(),
                    PartyRole.ReeferSubcontractor.toString(),
                    PartyRole.ShipTo.toString(),
                    PartyRole.ShipFrom.toString(),
                    PartyRole.IntermediateStopOff.toString()));

    private static final List<HaulageDateType> validHaulageDateSet = Arrays.asList(HaulageDateType.EstimatedDoorDeliveryDate,
            HaulageDateType.EarliestDropOffDate, HaulageDateType.ClosingDate, HaulageDateType.EmptyPositioningDate,
            HaulageDateType.FullPickUpDateTime, HaulageDateType.RequestedEmptyPickUpDate, HaulageDateType.StopOffPositioningDate);

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService, ValidationHelper validationHelper) {
        this.referenceDataService = referenceDataService;
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> executeEquipmentValidations(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        List<Equipment> equipmentList = bookingRequestContract.calcEquipment();

        for (int i = 0; i < equipmentList.size(); i++) {
            Equipment equipment = equipmentList.get(i);
            String equipmentSizeCode = getEquipmentSizeCodeValue(equipment);
            if (equipment != null) {
                Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(equipmentSizeCode);
                if (!containerType.isPresent()) {
                    errors.add(ValidationError.builder(messages, ERROR_215171)
                            .identifierValue(equipmentSizeCode)
                            .actualLength(i + 1).build());
                } else if(containerType.get().getTypeCategory().equals(REEFER)){
                    reeferContainerMustHaveTempOrNar(equipment, errors);
                    activeReeferFlagsWithoutTemperature(equipment, errors);
                    reeferContainerWithTempAndNar(equipment,errors);
                    reeferSettingDecimalCheck(equipment,errors);
                    reeferTemperatureFormatCheck(equipment, errors);
                } else if(containerType.get().getTypeCategory().equals(HYBRID)){
                    activeReeferFlagsWithoutTemperature(equipment, errors);
                    reeferContainerWithTempAndNar(equipment,errors);
                    reeferSettingDecimalCheck(equipment,errors);
                    reeferTemperatureFormatCheck(equipment, errors);
                }
                else {
                    nonControlledContainerWithTempOrNar(equipment, errors);
                }

            }

            if (bookingRequestContract.getServiceType() == ServiceType.FCLFCL ||
                    ServiceType.FCLFCL.name().equalsIgnoreCase(equipment.getServiceType())) {
                if (equipment.getCount() == null || equipment.getCount() < 1) {
                    errors.add(ValidationError.builder(messages, ERROR_200801)
                            .identifierValue(equipment.getIdentifierValue() != null ? equipment.getIdentifierValue() : "")
                            .actualLength(i + 1)
                            .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                }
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
            if (equipment.getHaulage() != null) {

                checkHaulageArrangement(equipment.getHaulage(), errors);

                if(equipment.getHaulage().getPoints() != null) {
                    for (HaulagePoint haulagePoint : equipment.getHaulage().getPoints()) {
                        // Haulage Party Validations
                        TransactionParty haulageParty = haulagePoint.getHaulageParty();
                        if (haulageParty != null && haulageParty.getContacts() != null
                                && haulageParty.getPartyRole() != null && validHaulagePartyRoleSet.contains(haulageParty.getPartyRole())) {

                            for (Contact contact : haulageParty.getContacts()) {
                                if (contact.getContactType().equals(ContactType.InformationContact)) {
                                    boolean contactDetailsExist;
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

                        if (haulageParty != null && validHaulagePartyRoleSet.contains(haulageParty.getPartyRole())) {
                            checkPartyIdentifierExists(haulageParty, errors);
                        }


                        // Haulage Date Validations
                        errors.addAll(haulagePoint.checkHaulageDate(validHaulageDateSet,
                                haulagePoint,
                                equipmentSizeCode,
                                equipment.getIdentifierValue(),
                                i,
                                validationHelper));
                    }
                }
            }//PDSUPPORT-130238
            /*else{
                checkHaulageArrangement(equipment.getHaulage(), errors);
            }*/

            //check references
            if(equipment.getReferences() != null){
                checkReferenceLength(equipment.getReferences(), errors);
            }

            if (equipment.getFumigationDateAndTime() != null) {
                // Fumigation date should always be in CCYYMMDDHHMM format
                Date date =Date.builder().dateValue(equipment.getFumigationDateAndTime().getDateValue())
                        .dateFormat(DateFormat.CCYYMMDDHHMM).build();
                if (!validationHelper.getDateValidations().isValidDateValue(date)
                        || DateFormat.CCYYMMDDHHMM != equipment.getFumigationDateAndTime().getDateFormat()) {
                    errors.add(ValidationError.builder(messages, ERROR_997009)
                            .datevalue(equipment.getFumigationDateAndTime().getDateValue())
                            .identifierValue(String.valueOf(equipment.getFumigationDateAndTime().getDateFormat()))
                            .actualLength(i + 1).build());
                }
            }
        }

        return errors;
    }


    private String getEquipmentSizeCodeValue(Equipment equipment) {
        return equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "";
    }

    // check party identifiers exists and party name exists
    private void checkPartyIdentifierExists(TransactionParty haulageParty, List<ValidationError> errors) {

        if ((haulageParty.getPartyAlias() == null || haulageParty.getPartyAlias().isEmpty())
                && (haulageParty.getPartyINTTRACompanyId() == null
                || haulageParty.getPartyINTTRACompanyId().isEmpty())
                && (haulageParty.getDunsNumber() == null || haulageParty.getDunsNumber().isEmpty())
                && (haulageParty.getPassThroughCode() == null
                || haulageParty.getPassThroughCode().isEmpty())
                && (haulageParty.getPartyName() == null || haulageParty.getPartyName().isEmpty())) {
            errors.add(ValidationError.builder(messages, ERROR_215285)
                    .partyRole(haulageParty.calcPartyRole().getDescription())
                    .build());
        }
    }


    private void checkReferenceLength(List<EquipmentReference> references, List<ValidationError> errors) {
        references.forEach(reference -> {
            switch (reference.getEquipmentReferenceType()) {
                case "UniqueConsignmentNumber":
                case "CanadianCargoControlNumber":
                    if (StringUtils.isNotBlank(reference.getEquipmentReferenceValue()) && reference.getEquipmentReferenceValue().length() > 45) {
                        errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                .name(EquipmentReferenceType.valueOf(reference.getEquipmentReferenceType()).getDescription())
                                .actualLength(45)
                                .identifierValue(reference.getEquipmentReferenceValue().substring(0, 25))
                                .build());
                    }
                    break;
                default:
                    if (StringUtils.isNotBlank(reference.getEquipmentReferenceValue()) && reference.getEquipmentReferenceValue().length() > 35) {
                        errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                .name(EquipmentReferenceType.valueOf(reference.getEquipmentReferenceType()).getDescription())
                                .actualLength(35)
                                .identifierValue(reference.getEquipmentReferenceValue().substring(0, 25))
                                .build());
                    }
                    break;

            }
        });
    }

    //200614 - A temperature setting or non-operating designation is required for a reefer container.
    private void reeferContainerMustHaveTempOrNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() == null && !equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200614).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    //200615 - A temperature setting or non-operating designation cannot be provided for a container that is not a reefer or hybrid.
    private void nonControlledContainerWithTempOrNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() != null || equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200615).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    //215235 - Temperature variance details cannot be provided for equipment without an active temperature setting.
    private void activeReeferFlagsWithoutTemperature(Equipment equipment, List<ValidationError> errors) {
        if (equipment.getReeferHandling() != null && equipment.getTemperature() == null) {
            if (StringUtils.isNotBlank(equipment.getReeferHandling().getTemperatureVariance())
                    || equipment.getReeferHandling().isHumidity()
                    || StringUtils.isNotBlank(equipment.getReeferHandling().getComments())
                    || equipment.getReeferHandling().isVentClosed()) {
                errors.add(ValidationError.builder(messages, ERROR_215235).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
            }
        }
    }

    //200616 - A temperature setting cannot be provided for a non-operating reefer.
    private void reeferContainerWithTempAndNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() != null && equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200616).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    //215332: The format of the container temperature setting is invalid.
    private void reeferTemperatureFormatCheck(Equipment equipment, List<ValidationError> errors) {
        if(equipment.getTemperature() != null) {
            String temperatureValue = equipment.getTemperature().getValue();
            String convertedTemp = TemperatureFormatValidationAndConversion.validateAndConvertValues(temperatureValue);
            if (convertedTemp == null) {
                errors.add(ValidationError.builder(messages, ERROR_215332).build());
            } else {
                equipment.getTemperature().setValue(convertedTemp);
            }
        }
    }

    private void reeferSettingDecimalCheck(Equipment equipment, List<ValidationError> errors){

        if(equipment.getAirFlow() != null && equipment.getAirFlow().getValue() != null){
            if(!(validationHelper.checkForPositiveWholeNumber(equipment.getAirFlow().getValue().toString())
                    || validationHelper.checkForTwoDecimalPoint(equipment.getAirFlow().getValue().toString()))) {
                errors.add(ValidationError.builder(messages, ERROR_215184)
                        .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                        .build());
            }

        }

        if(equipment.getAtmosphere() != null){
            Atmosphere humidity = equipment.getAtmosphere()
                    .stream()
                    .filter(x -> x.getGasType()
                            .equals(GasType.HUMIDITY))
                    .findFirst()
                    .orElse(null);

            if (humidity != null && humidity.getSettingValue() != null) {
                if (!(validationHelper.checkForPositiveWholeNumber(humidity.getSettingValue())
                        || validationHelper.checkForTwoDecimalPoint(humidity.getSettingValue()))) {
                    errors.add(ValidationError.builder(messages, ERROR_215184)
                            .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                            .build());
                }
            }
        }
    }

    //221108:A booking request must include equipment information
    public List<ValidationError> checkEquipmentCount(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> error = new ArrayList<>();
        List<Equipment> equipmentList = bookingRequestContract.calcEquipment();

        if (bookingRequestContract.getServiceType() == ServiceType.FCLFCL && equipmentList.size() == 0
                && !(bookingRequestContract.isCargoRoRoIndicator() ||
                bookingRequestContract.isCargoBreakBulkIndicator())) {
            error.add(ValidationError.builder(messages, ERROR_221108).build());
        }
        return error;
    }

    private void checkHaulageArrangement(EquipmentHaulage haulage, List<ValidationError> errors) {
        if ((haulage == null || isBlank(haulage.getArrangement()))){
                if(!errors.stream().anyMatch(error->error.getCode().equals(ERROR_997019))) {
                    errors.add(ValidationError.builder(messages, ERROR_997019)
                            .build());
                }
        }else if (!EnumUtils.isValidEnum(HaulageArrangementType.class, haulage.getArrangement())
                && !errors.stream().anyMatch(error->error.getCode().equals(ERROR_997020))){
            errors.add(ValidationError.builder(messages, ERROR_997020)
                    .build());
        }
    }
}

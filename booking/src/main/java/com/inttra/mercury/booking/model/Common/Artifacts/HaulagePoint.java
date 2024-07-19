package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class HaulagePoint {
    @Valid
    private TransactionParty haulageParty;

    @Valid
    private List<HaulageDate> dates = new ArrayList<>();

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private static final MessageSupport haulageLocationTypes = new MessageSupport("HaulageLocationType");

    private static final String ERROR_215295 = "215295";
    private static final String ERROR_215294 = "215294";
    private static final String ERROR_200669 = "200669";
    public static final String ERROR_221092 = "221092";

    // check Equipment Positioning Time Component
    public List<ValidationError> checkHaulageDate(List<HaulageDateType> validHaulageDateSet,
                                                        HaulagePoint haulagePoint,
                                                        String equipmentSizeCode,
                                                        String equipmentNumber,
                                                        int equipmentIndex,
                                                        ValidationHelper validationHelper) {
        List<ValidationError> errors = new ArrayList<>();

        if (haulagePoint != null && haulagePoint.getDates() != null) {

            PartyRole partyRole = null;
            if (haulagePoint.getHaulageParty() != null) {
                partyRole = haulagePoint.getHaulageParty().calcPartyRole();
            }
            PartyRole finalPartyRole = partyRole;
            haulagePoint.getDates().stream().filter(Objects::nonNull).forEach(haulageDate -> {

                if (validHaulageDateSet.contains(haulageDate.getDateType())) {

                    String haulageDateValue = haulageDate.getDateValue();
                    HaulageDateType haulageDateType = haulageDate.getDateType();

                    if (haulageDate.getDateFormat() != null && !StringUtils.isEmpty(haulageDate.getDateValue())) {

                        if (DateFormat.CCYYMMDD.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                            errors.add(ValidationError.builder(messages, ERROR_215294)
                                    .locationDateType(haulageDateType.getDescription())
                                    .datevalue(haulageDateValue)
                                    .locationType(getHaulageLocationTypeDescription(finalPartyRole == null ? "" : finalPartyRole.toString()))
                                    .actualLength(equipmentIndex)
                                    .equipmentSizeCodeType(equipmentSizeCode)
                                    .build());
                        } else if (DateFormat.CCYYMMDDHHMM.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                            errors.add(ValidationError.builder(messages, ERROR_215295)
                                    .locationDateType(haulageDateType.getDescription())
                                    .datevalue(haulageDateValue)
                                    .locationType(getHaulageLocationTypeDescription(finalPartyRole == null ? "" : finalPartyRole.toString()))
                                    .actualLength(equipmentIndex)
                                    .equipmentSizeCodeType(equipmentSizeCode)
                                    .build());
                        }

                        // Haulage Date is within 400 days
                        LocalDate today = LocalDate.now();
                        DateFormat dateFormat = DateFormat.CCYYMMDD;
                        haulageDateValue = haulageDateValue.length() > 8 ? haulageDateValue.substring(0, 8) : haulageDateValue;
                        LocalDate localDate = validationHelper.getDateValidations().isValidDateValue(haulageDate) ? dateFormat.toLocalDateTime(haulageDateValue).toLocalDate() : null;

                        if (localDate != null && Math.abs(ChronoUnit.DAYS.between(localDate, today)) > 400) {
                            errors.add(ValidationError.builder(messages, ERROR_200669)
                                    .locationDateType(haulageDateType.getDescription())
                                    .datevalue(haulageDateValue)
                                    .locationType(getHaulageLocationTypeDescription(finalPartyRole == null ? "" : finalPartyRole.toString()))
                                    .actualLength(equipmentIndex)
                                    .equipmentSizeCodeType(equipmentSizeCode)
                                    .identifierValue(equipmentNumber)
                                    .systemdate(today.toString())
                                    .build());
                        }
                    }

                    if (finalPartyRole != null && !finalPartyRole.equals(PartyRole.EmptyPickUp)
                            && haulageDateType.equals(HaulageDateType.RequestedEmptyPickUpDate)) {
                        errors.add(ValidationError.builder(messages, ERROR_221092)
                                .locationDateType(haulageDateType.getDescription())
                                .datevalue(haulageDateValue == null ? "" : haulageDateValue)
                                .actualLength(equipmentIndex)
                                .equipmentSizeCodeType(equipmentSizeCode == null ? "" : equipmentSizeCode)
                                .identifierValue(equipmentNumber == null ? "" : equipmentNumber)
                                .build());
                    }
                }
            });
    }
        return errors;
}
    private String getHaulageLocationTypeDescription(String locationType) {
        return haulageLocationTypes.getString(locationType, Locale.getDefault(), "");
    }

    public HaulageDate calcDate(HaulageDateType haulageDateType) {
    	if (dates != null) {
    		return dates.stream().filter(x -> x.getDateType().equals(haulageDateType)).findFirst().orElse(null);
    	}
    	else {
    		return null;
    	}
    }
    
    @JsonIgnore
    public boolean isShipFrom() {
    	return haulageParty != null && String.valueOf(PartyRole.ShipFrom).equals(haulageParty.getPartyRole());
    }

    @JsonIgnore
    public boolean isShipTo() {
        return haulageParty != null && String.valueOf(PartyRole.ShipTo).equals(haulageParty.getPartyRole());
    }
    
}

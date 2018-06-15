package com.inttra.mercury.booking.model.Common.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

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

import javax.validation.Valid;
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

    // check Equipment Positioning Time Component
    public  List<ValidationError> checkHaulageDateFormat(List<HaulageDateType> validHaulageDateSet,
                                                         HaulagePoint haulagePoint,
                                                         String equipmentSizeCode,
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

                if (validHaulageDateSet.contains(haulageDate.getDateType()) &&
                        haulageDate.getDateFormat() != null && !StringUtils.isEmpty(haulageDate.getDateValue())) {
                    if (DateFormat.CCYYMMDD.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                        errors.add(ValidationError.builder(messages, ERROR_215294)
                                .locationDateType(haulageDate.getDateType().getDescription())
                                .datevalue(haulageDate.getDateValue())
                                .locationType(getHaulageLocationTypeDescription(finalPartyRole == null ? "" : finalPartyRole.toString()))
                                .actualLength(equipmentIndex)
                                .equipmentSizeCodeType(equipmentSizeCode)
                                .build());
                    } else if (DateFormat.CCYYMMDDHHMM.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                        errors.add(ValidationError.builder(messages, ERROR_215295)
                                .locationDateType(haulageDate.getDateType().getDescription())
                                .datevalue(haulageDate.getDateValue())
                                .locationType(getHaulageLocationTypeDescription(finalPartyRole == null ? "" : finalPartyRole.toString()))
                                .actualLength(equipmentIndex)
                                .equipmentSizeCodeType(equipmentSizeCode)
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
}

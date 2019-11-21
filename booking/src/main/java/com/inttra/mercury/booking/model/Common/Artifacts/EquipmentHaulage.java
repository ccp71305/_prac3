package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.util.EnumValidator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class EquipmentHaulage {
    @JsonIgnore
    private static final String ERROR_555555 = "555555";

    @JsonProperty
    @EnumValidator(enumType = HaulageArrangementType.class, message = ERROR_555555)
    private String arrangement;

    @Valid
    private List<HaulagePoint> points = new ArrayList<>();

    @JsonIgnore
    public HaulageArrangementType getArrangementType() {
        return Arrays.stream(HaulageArrangementType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.arrangement))
                .findFirst()
                .orElse(null);
    }
}

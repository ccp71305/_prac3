package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateType;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
@Builder
public class HaulageDate extends Date {

  private String haulageDateType;

  @JsonIgnore
  public DateType getDateType() {
    return Arrays.stream(DateType.values())
        .filter(value -> value.toString().equalsIgnoreCase(this.haulageDateType))
        .findFirst()
        .orElse(null);
  }
}

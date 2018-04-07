package com.inttra.mercury.booking.model.Common.Artifacts;

import java.time.LocalDateTime;
import java.util.Arrays;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.DateType;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class HaulageDate extends Date {

  private String haulageDateType;

  public HaulageDate(LocalDateTime localDateTime, BCHaulageDateType haulageDateType) {
	  super(localDateTime);
	  this.haulageDateType = String.valueOf(haulageDateType);
  }
  
  @JsonIgnore
  public DateType getDateType() {
    return Arrays.stream(DateType.values())
        .filter(value -> value.toString().equalsIgnoreCase(this.haulageDateType))
        .findFirst()
        .orElse(null);
  }
}

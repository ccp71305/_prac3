package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.BCHaulageParty;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.BCHaulageDate;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCHaulagePoint {
  private BCHaulageParty party;

  private List<BCHaulageDate> dates = new ArrayList<BCHaulageDate>();

  public void addHaulageDate(BCHaulageDate date) {
    if (this.dates == null) this.dates = new ArrayList<BCHaulageDate>();

    this.dates.add(date);
  }
}

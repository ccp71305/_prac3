package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRHaulageDate;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRHaulageParty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BRHaulagePoint {

  private BRHaulageParty party;

  private List<BRHaulageDate> dates = new ArrayList<BRHaulageDate>();

  public void addHaulageDate(BRHaulageDate date) {
    if (this.dates == null) this.dates = new ArrayList<BRHaulageDate>();

    this.dates.add(date);
  }
}

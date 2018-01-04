package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.BCHaulagePoint;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCEquipmentHaulage {

  @DynamoDBTypeConvertedEnum private HaulageArrangementType arrangement;

  private List<BCHaulagePoint> points = new ArrayList<BCHaulagePoint>();

  public void addPoint(BCHaulagePoint point) {
    if (points == null) this.points = new ArrayList<BCHaulagePoint>();
    points.add(point);
  }
}

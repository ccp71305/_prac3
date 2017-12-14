package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoReeferDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.InnerPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ReeferDetails;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OuterPackage {

  private PackageDetails packageDetails;

  private CargoReeferDetails reeferDetails;

  private List<InnerPackage> innerPackages = new ArrayList<InnerPackage>();

  public void addInnerPackage(InnerPackage innerPackage) {
    if (this.innerPackages == null) {
      this.innerPackages = new ArrayList<InnerPackage>();
    }
    this.innerPackages.add(innerPackage);
  }
}

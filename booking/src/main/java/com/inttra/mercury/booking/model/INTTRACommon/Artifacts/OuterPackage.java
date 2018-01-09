package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import java.util.ArrayList;
import java.util.List;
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

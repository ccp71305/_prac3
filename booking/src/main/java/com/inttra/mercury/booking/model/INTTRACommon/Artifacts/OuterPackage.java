package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OuterPackage {

	@Valid
    private PackageDetails packageDetails;

	@Valid
    private CargoReeferDetails reeferDetails;

	@Valid
    private List<InnerPackage> innerPackages = new ArrayList<InnerPackage>();

    public void addInnerPackage(InnerPackage innerPackage) {
        if (this.innerPackages == null) {
            this.innerPackages = new ArrayList<InnerPackage>();
        }
        this.innerPackages.add(innerPackage);
    }
}

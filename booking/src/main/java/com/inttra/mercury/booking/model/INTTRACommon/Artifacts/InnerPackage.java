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
public class InnerPackage {

	@Valid
    private PackageDetails packageDetails;

	@Valid
    private List<PackageDetails> innerinnerPackageList = new ArrayList<PackageDetails>();

    public void addInnerInnerPackage(PackageDetails packageDetails) {
        if (this.innerinnerPackageList == null) {
            this.innerinnerPackageList = new ArrayList<PackageDetails>();
        }
        innerinnerPackageList.add(packageDetails);
    }
}

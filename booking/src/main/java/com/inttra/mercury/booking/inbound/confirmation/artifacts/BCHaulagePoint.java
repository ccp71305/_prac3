package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCHaulagePoint {
	
	@Valid
    private BCHaulageParty party;

	@Valid
    private List<BCHaulageDate> dates = new ArrayList<BCHaulageDate>();

    public void addHaulageDate(BCHaulageDate date) {
        if (this.dates == null) {
            this.dates = new ArrayList<BCHaulageDate>();
        }

        this.dates.add(date);
    }
}

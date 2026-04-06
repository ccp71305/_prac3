package com.inttra.mercury.booking.outbound.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
public class NotificationCollector {
    
    private List<String> pushNTEmails;
    private boolean isCarrierStatus; 
    private String inttraCompanyId;
    private String partyRole;
    private String bookingState;
    
    
}

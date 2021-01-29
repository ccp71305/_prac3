package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraCarrier {
    private Long carrierId;
    private String carrierName;
}

package com.inttra.mercury.carrierservice.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Builder
@Data
@NoArgsConstructor
public class ServiceByPortsPredicate {
    private Set<Integer> loadLocationIds;
    private Set<Integer> dischargeLocationIds;
    private Integer carrierParticipantId;
}

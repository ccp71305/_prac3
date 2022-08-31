package com.inttra.mercury.connections.model.connectionrules;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ParticipantConnectionRules {

    private int totalCount;
    private List<ConnectionRule> rules;
}

package com.inttra.mercury.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ParticipantIdentifierValue <T extends Integer & String>{
    private T value;
}

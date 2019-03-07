package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Change {

    private String change;

    private List<SubChanges> subChanges;
}

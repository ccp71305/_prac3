package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubChanges {

    private ChangeType changeType;

    private List<String> changes;

}

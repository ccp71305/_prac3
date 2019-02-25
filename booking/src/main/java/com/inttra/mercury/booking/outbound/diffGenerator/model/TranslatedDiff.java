package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslatedDiff {

    private ArtifactType diffType;

    private Map<ChangeType,List<String>> changes;

}

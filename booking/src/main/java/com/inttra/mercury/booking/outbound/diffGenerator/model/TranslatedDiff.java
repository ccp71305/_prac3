package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslatedDiff {

    @Getter
    private ArtifactType diffType;

    @Getter
    private Map<ChangeType,List<String>> changes;

}

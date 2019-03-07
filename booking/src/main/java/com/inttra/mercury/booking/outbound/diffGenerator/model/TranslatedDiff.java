package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TranslatedDiff {

    private ArtifactType diffType;

    private List<Change> changes;

    private List<String> additions;

    private List<String> deletions;

}

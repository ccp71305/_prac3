package com.inttra.mercury.visibility.inbound.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContainerEventMigrationResult {
    List<ContainerEventMigrationDetail> containerEventMigrationDetails;
}

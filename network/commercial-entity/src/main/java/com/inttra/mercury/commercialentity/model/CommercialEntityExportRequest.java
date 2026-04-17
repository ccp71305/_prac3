package com.inttra.mercury.commercialentity.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommercialEntityExportRequest {
    private List<Integer> commercialEntityIds;
}

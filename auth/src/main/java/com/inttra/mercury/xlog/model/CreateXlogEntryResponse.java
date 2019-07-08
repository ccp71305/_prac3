package com.inttra.mercury.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CreateXlogEntryResponse {
    private ResponseStatusTypeValues responseStatus;
    private String xlogId;
    private String errorText;
}

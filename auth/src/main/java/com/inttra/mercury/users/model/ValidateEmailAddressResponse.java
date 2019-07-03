package com.inttra.mercury.users.model;

import com.inttra.mercury.xlog.model.ResponseStatusTypeValues;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidateEmailAddressResponse {
    private String xLogId;
    private ResponseStatusTypeValues responseStatusType;
    private String errorText;
}

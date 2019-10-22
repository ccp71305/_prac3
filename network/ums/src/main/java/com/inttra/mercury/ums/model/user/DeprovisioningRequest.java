package com.inttra.mercury.ums.model.user;

import com.inttra.mercury.ums.model.selections.Selections;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DeprovisioningRequest {
    @Valid
    @NonNull
    private Selections selections;
}

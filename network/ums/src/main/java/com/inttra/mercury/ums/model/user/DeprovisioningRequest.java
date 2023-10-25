package com.inttra.mercury.ums.model.user;

import com.inttra.mercury.ums.model.selections.Selection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DeprovisioningRequest {

    @NonNull
    @Valid
    private List<Selection> selections;
}

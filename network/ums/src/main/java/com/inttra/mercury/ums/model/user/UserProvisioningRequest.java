package com.inttra.mercury.ums.model.user;

import com.inttra.mercury.ums.model.selections.Selection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@EqualsAndHashCode
public class UserProvisioningRequest {

    @NonNull
    @Valid
    private UmsUser user;

    @NonNull
    @Valid
    private List<Selection> selections;
}

package com.inttra.mercury.ums.model.user;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisioningModificationRequest {
    private List<UserSelection> oldSelections;
    private List<UserSelection> newSelections;
}
